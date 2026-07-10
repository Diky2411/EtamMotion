package com.etamotion.ui

import android.Manifest
import android.app.AlertDialog
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.etamotion.R
import com.etamotion.adapter.HistoryAdapter
import com.etamotion.databinding.FragmentTrackingBinding
import com.etamotion.db.DatabaseHelper
import com.etamotion.service.TrackingService
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.util.*

class TrackingFragment : Fragment() {

    private var _binding: FragmentTrackingBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var locationOverlay: MyLocationNewOverlay
    private var pathOverlay: Polyline? = null

    private var trackingService: TrackingService? = null
    private var isBound = false

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as TrackingService.LocalBinder
            trackingService = binder.getService()
            isBound = true
            if (_binding != null) setupObservers()
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            isBound = false
            trackingService = null
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineLocation = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val activityRec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions[Manifest.permission.ACTIVITY_RECOGNITION] ?: false
        } else true
        
        if (!fineLocation) {
            Toast.makeText(requireContext(), "Izin lokasi diperlukan untuk pelacakan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        Configuration.getInstance().load(requireContext(), PreferenceManager.getDefaultSharedPreferences(requireContext()))
        _binding = FragmentTrackingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        setupMap()
        setupRecyclerView()
        loadHistory()
        checkPermissions()

        binding.btnStartStop.setOnClickListener {
            if (trackingService?.isTracking?.value == false) startRun() else confirmStop()
        }

        binding.btnPauseResume.setOnClickListener {
            if (trackingService?.isPaused?.value == true) {
                sendCommandToService(TrackingService.ACTION_RESUME)
            } else {
                sendCommandToService(TrackingService.ACTION_PAUSE)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(requireContext(), TrackingService::class.java).also { intent ->
            requireContext().bindService(intent, connection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            requireContext().unbindService(connection)
            isBound = false
        }
    }

    private fun setupObservers() {
        trackingService?.let { service ->
            service.isTracking.observe(viewLifecycleOwner) { isTracking ->
                updateUIState(isTracking, service.isPaused.value ?: false)
            }
            service.isPaused.observe(viewLifecycleOwner) { isPaused ->
                updateUIState(service.isTracking.value ?: false, isPaused)
            }
            service.distanceKm.observe(viewLifecycleOwner) { distance ->
                binding.tvDistance.text = String.format(Locale.US, "%.2f", distance)
                updatePaceAndCalories(distance, service.elapsedSeconds.value ?: 0)
            }
            service.steps.observe(viewLifecycleOwner) { steps ->
                binding.tvStepsRun.text = steps.toString()
            }
            service.elapsedSeconds.observe(viewLifecycleOwner) { seconds ->
                binding.tvTimer.text = formatTime(seconds)
                updatePaceAndCalories(service.distanceKm.value ?: 0.0, seconds)
            }
            service.currentLocation.observe(viewLifecycleOwner) { location ->
                location?.let {
                    val geoPoint = GeoPoint(it.latitude, it.longitude)
                    if (locationOverlay.isFollowLocationEnabled) {
                        binding.mapView.controller.animateTo(geoPoint)
                    }
                    binding.tvCurrentLocation.text = String.format(Locale.US, "Lat: %.4f, Lon: %.4f", it.latitude, it.longitude)
                    
                    // Update GPS status visual
                    binding.tvGps.text = "GPS ACTIVE"
                    binding.gpsDot.backgroundTintList = ContextCompat.getColorStateList(requireContext(), R.color.neon_green)
                }
            }
            service.pathPoints.observe(viewLifecycleOwner) { points ->
                pathOverlay?.setPoints(points)
                binding.mapView.invalidate()
            }
        }
    }

    private fun updateUIState(isTracking: Boolean, isPaused: Boolean) {
        if (isTracking) {
            binding.btnStartStop.text = "Hentikan Lari"
            binding.btnStartStop.setIconResource(R.drawable.ic_stop)
            binding.btnStartStop.setBackgroundResource(R.drawable.bg_button_red)
            binding.btnPauseResume.visibility = View.VISIBLE
            
            if (isPaused) {
                binding.btnPauseResume.text = "Lanjutkan"
                binding.btnPauseResume.setIconResource(R.drawable.ic_play)
                binding.btnPauseResume.setBackgroundResource(R.drawable.bg_button_accent)
                binding.btnPauseResume.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                binding.btnPauseResume.iconTint = ContextCompat.getColorStateList(requireContext(), R.color.black)
            } else {
                binding.btnPauseResume.text = "Jeda"
                binding.btnPauseResume.setIconResource(android.R.drawable.ic_media_pause)
                binding.btnPauseResume.setBackgroundResource(R.drawable.bg_card)
                binding.btnPauseResume.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                binding.btnPauseResume.iconTint = ContextCompat.getColorStateList(requireContext(), R.color.white)
            }
        } else {
            binding.btnStartStop.text = "Mulai Lari"
            binding.btnStartStop.setIconResource(R.drawable.ic_play)
            binding.btnStartStop.setBackgroundResource(R.drawable.bg_button_accent)
            binding.btnPauseResume.visibility = View.GONE
        }
    }

    private fun updatePaceAndCalories(distance: Double, seconds: Int) {
        val paceS = if (distance > 0.005) (seconds / distance).toInt() else 0
        binding.tvPace.text = if (paceS > 0)
            "${paceS / 60}'${String.format(Locale.US, "%02d", paceS % 60)}\""
        else "--'--\""

        binding.tvCaloriesRun.text = (distance * 60).toInt().toString()
    }

    private fun setupMap() {
        with(binding.mapView) {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(18.0)
            
            pathOverlay = Polyline().apply {
                outlinePaint.color = ContextCompat.getColor(requireContext(), R.color.accent)
                outlinePaint.strokeWidth = 12f
            }
            overlays.add(pathOverlay)
            
            locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(requireContext()), this)
            locationOverlay.enableMyLocation()
            locationOverlay.enableFollowLocation()
            overlays.add(locationOverlay)
        }
    }

    private fun checkPermissions() {
        val permissions = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val missingPermissions = permissions.filter {
            ContextCompat.checkSelfPermission(requireContext(), it) != PackageManager.PERMISSION_GRANTED
        }

        if (missingPermissions.isNotEmpty()) {
            requestPermissionLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    private fun setupRecyclerView() {
        historyAdapter = HistoryAdapter(mutableListOf()) { run ->
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus Riwayat")
                .setMessage("Hapus data lari ${run.tanggal}?")
                .setPositiveButton("Hapus") { _, _ ->
                    db.deleteRun(run.id)
                    loadHistory()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = historyAdapter
    }

    private fun loadHistory() {
        val runs = db.getAllRuns()
        historyAdapter.updateData(runs.toMutableList())
        binding.tvNoHistory.visibility = if (runs.isEmpty()) View.VISIBLE else View.GONE
        binding.rvHistory.visibility = if (runs.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun startRun() {
        sendCommandToService(TrackingService.ACTION_START)
        locationOverlay.enableFollowLocation()
        pathOverlay?.setPoints(mutableListOf())
    }

    private fun sendCommandToService(action: String) {
        Intent(requireContext(), TrackingService::class.java).also {
            it.action = action
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                requireContext().startForegroundService(it)
            } else {
                requireContext().startService(it)
            }
        }
    }

    private fun confirmStop() {
        val distance = trackingService?.distanceKm?.value ?: 0.0
        val seconds = trackingService?.elapsedSeconds?.value ?: 0
        
        AlertDialog.Builder(requireContext())
            .setTitle("Hentikan Lari?")
            .setMessage(String.format(Locale.US, "Jarak: %.2f km\nDurasi: %s\n\nSimpan hasil lari ini?",
                distance, formatTime(seconds)))
            .setPositiveButton("Ya, Simpan") { _, _ -> stopAndSave() }
            .setNegativeButton("Buang") { _, _ -> stopDiscard() }
            .setNeutralButton("Lanjut", null)
            .show()
    }

    private fun stopAndSave() {
        val distance = trackingService?.distanceKm?.value ?: 0.0
        val seconds = trackingService?.elapsedSeconds?.value ?: 0
        val steps = trackingService?.steps?.value ?: 0
        val calories = (distance * 60).toInt()

        db.insertRun(distance, seconds, calories, steps)
        sendCommandToService(TrackingService.ACTION_STOP)

        Toast.makeText(requireContext(), "✅ Hasil lari berhasil disimpan!", Toast.LENGTH_SHORT).show()
        loadHistory()
        resetUI()
    }

    private fun stopDiscard() {
        sendCommandToService(TrackingService.ACTION_STOP)
        resetUI()
    }

    private fun resetUI() {
        binding.tvTimer.text = "00:00"
        binding.tvDistance.text = "0.00"
        binding.tvPace.text = "--'--\""
        binding.tvCaloriesRun.text = "0"
        binding.tvStepsRun.text = "0"
        pathOverlay?.setPoints(mutableListOf())
    }

    private fun formatTime(s: Int): String =
        "${String.format(Locale.US, "%02d", s / 60)}:${String.format(Locale.US, "%02d", s % 60)}"

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
