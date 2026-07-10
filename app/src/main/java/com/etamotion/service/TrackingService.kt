package com.etamotion.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import com.etamotion.MainActivity
import com.etamotion.R
import com.google.android.gms.location.*
import org.osmdroid.util.GeoPoint
import java.util.*
import kotlin.collections.ArrayDeque

class TrackingService : Service(), SensorEventListener {

    private val binder = LocalBinder()
    
    val distanceKm = MutableLiveData<Double>(0.0)
    val steps = MutableLiveData<Int>(0)
    val currentLocation = MutableLiveData<Location?>()
    val pathPoints = MutableLiveData<MutableList<GeoPoint>>(mutableListOf())
    val isTracking = MutableLiveData<Boolean>(false)
    val isPaused = MutableLiveData<Boolean>(false)
    val elapsedSeconds = MutableLiveData<Int>(0)

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private lateinit var sensorManager: SensorManager
    
    private var lastLocation: Location? = null
    private var initialStepCount = -1
    
    // GPS Smoothing
    private val locationWindow = ArrayDeque<Location>(5)
    private val WINDOW_SIZE = 5

    // Auto-pause variables
    private var lastMovementTime = System.currentTimeMillis()
    private val AUTO_PAUSE_SPEED_THRESHOLD = 0.5f // m/s
    private val AUTO_RESUME_SPEED_THRESHOLD = 1.0f // m/s
    private val AUTO_PAUSE_DELAY_MS = 10000L // 10 seconds

    private var timerHandler = android.os.Handler(Looper.getMainLooper())
    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isTracking.value == true && isPaused.value == false) {
                elapsedSeconds.postValue((elapsedSeconds.value ?: 0) + 1)
                
                // Auto-pause check: if speed has been low for too long
                if (System.currentTimeMillis() - lastMovementTime > AUTO_PAUSE_DELAY_MS) {
                    pauseTracking()
                }
            }
            if (isTracking.value == true) {
                timerHandler.postDelayed(this, 1000)
            }
        }
    }

    companion object {
        const val CHANNEL_ID = "tracking_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_START = "ACTION_START"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_RESUME = "ACTION_RESUME"
        const val ACTION_STOP = "ACTION_STOP"
    }

    inner class LocalBinder : Binder() {
        fun getService(): TrackingService = this@TrackingService
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        initLocationCallback()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            when (it.action) {
                ACTION_START -> startTracking()
                ACTION_PAUSE -> pauseTracking()
                ACTION_RESUME -> resumeTracking()
                ACTION_STOP -> stopTracking()
            }
        }
        return START_STICKY
    }

    private fun initLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (loc in locationResult.locations) {
                    if (loc.accuracy > 12) continue
                    
                    // Apply smoothing logic
                    val smoothedLocation = getSmoothedLocation(loc)
                    currentLocation.postValue(smoothedLocation)
                    
                    val speed = if (loc.hasSpeed()) loc.speed else 0.0f

                    // Auto-resume logic
                    if (isTracking.value == true && isPaused.value == true) {
                        if (speed > AUTO_RESUME_SPEED_THRESHOLD) {
                            resumeTracking()
                        }
                    }

                    // Reset movement timer if user is moving above threshold
                    if (speed >= AUTO_PAUSE_SPEED_THRESHOLD) {
                        lastMovementTime = System.currentTimeMillis()
                    }

                    if (isTracking.value == true && isPaused.value == false) {
                        val geoPoint = GeoPoint(smoothedLocation.latitude, smoothedLocation.longitude)
                        val currentPath = pathPoints.value ?: mutableListOf()
                        currentPath.add(geoPoint)
                        pathPoints.postValue(currentPath)

                        if (lastLocation != null) {
                            val distanceChange = lastLocation!!.distanceTo(smoothedLocation)
                            // Filter jumping
                            if (distanceChange in 0.5..60.0) { 
                                distanceKm.postValue((distanceKm.value ?: 0.0) + (distanceChange / 1000.0))
                            }
                        }
                        lastLocation = smoothedLocation
                        updateNotification()
                    }
                }
            }
        }
    }

    private fun getSmoothedLocation(newLocation: Location): Location {
        if (locationWindow.size >= WINDOW_SIZE) {
            locationWindow.removeFirst()
        }
        locationWindow.addLast(newLocation)

        var avgLat = 0.0
        var avgLon = 0.0
        for (loc in locationWindow) {
            avgLat += loc.latitude
            avgLon += loc.longitude
        }
        avgLat /= locationWindow.size
        avgLon /= locationWindow.size

        val smoothed = Location(newLocation)
        smoothed.latitude = avgLat
        smoothed.longitude = avgLon
        return smoothed
    }

    private fun startTracking() {
        if (isTracking.value == true) return
        isTracking.postValue(true)
        isPaused.postValue(false)
        distanceKm.postValue(0.0)
        steps.postValue(0)
        elapsedSeconds.postValue(0)
        pathPoints.postValue(mutableListOf())
        lastLocation = null
        initialStepCount = -1
        lastMovementTime = System.currentTimeMillis()
        locationWindow.clear()
        
        startForeground(NOTIFICATION_ID, getNotification("Pelacakan dimulai..."))
        startLocationUpdates()
        startStepUpdates()
        timerHandler.removeCallbacks(timerRunnable)
        timerHandler.post(timerRunnable)
    }

    fun pauseTracking() {
        if (isTracking.value == true && isPaused.value == false) {
            isPaused.postValue(true)
            lastLocation = null // Important to avoid distance "jumps" when resuming
            locationWindow.clear()
            updateNotification()
        }
    }

    fun resumeTracking() {
        if (isTracking.value == true && isPaused.value == true) {
            isPaused.postValue(false)
            lastMovementTime = System.currentTimeMillis()
            updateNotification()
        }
    }

    fun stopTracking() {
        isTracking.postValue(false)
        isPaused.postValue(false)
        timerHandler.removeCallbacks(timerRunnable)
        fusedLocationClient.removeLocationUpdates(locationCallback)
        sensorManager.unregisterListener(this)
        locationWindow.clear()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun startLocationUpdates() {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
            .setMinUpdateIntervalMillis(1000)
            .build()
        try {
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
        } catch (e: SecurityException) {}
    }

    private fun startStepUpdates() {
        val stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (isTracking.value == true && isPaused.value == false && event?.sensor?.type == Sensor.TYPE_STEP_COUNTER) {
            val totalSteps = event.values[0].toInt()
            if (initialStepCount == -1) initialStepCount = totalSteps
            steps.postValue(totalSteps - initialStepCount)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun updateNotification() {
        val statusText = if (isPaused.value == true) "DIJEDA" else "BERJALAN"
        val distance = String.format(Locale.US, "%.2f km", distanceKm.value ?: 0.0)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, getNotification("Status: $statusText | Jarak: $distance"))
    }

    private fun getNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java).apply { 
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP 
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("EtaMotion Run Tracker")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_run)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (isTracking.value == true) {
            if (isPaused.value == true) {
                val resumeIntent = Intent(this, TrackingService::class.java).apply { action = ACTION_RESUME }
                val resumePendingIntent = PendingIntent.getService(this, 1, resumeIntent, PendingIntent.FLAG_IMMUTABLE)
                builder.addAction(R.drawable.ic_play, "Lanjutkan", resumePendingIntent)
            } else {
                val pauseIntent = Intent(this, TrackingService::class.java).apply { action = ACTION_PAUSE }
                val pausePendingIntent = PendingIntent.getService(this, 2, pauseIntent, PendingIntent.FLAG_IMMUTABLE)
                // Use system pause icon as ic_pause is not confirmed in project resources
                builder.addAction(android.R.drawable.ic_media_pause, "Jeda", pausePendingIntent)
            }
        }

        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, 
                "Tracking", 
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
