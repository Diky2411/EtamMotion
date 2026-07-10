package com.etamotion.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.etamotion.R
import com.etamotion.adapter.LokasiAdapter
import com.etamotion.databinding.BottomSheetDetailLokasiBinding
import com.etamotion.databinding.FragmentLokasiBinding
import com.etamotion.model.Lokasi
import com.etamotion.util.DataRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import java.util.Locale

class LokasiFragment : Fragment() {

    private var _binding: FragmentLokasiBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: LokasiAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    
    private var activeCity = "Balikpapan"
    private var activeFilter = "Semua"
    private var searchQuery = ""
    private var userLocation: Location? = null

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            getCurrentLocation()
        } else {
            Toast.makeText(requireContext(), "Izin lokasi ditolak, jarak tidak dapat dihitung", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLokasiBinding.inflate(inflater, container, false)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = LokasiAdapter(
            mutableListOf(),
            onFavClick = { lokasi ->
                toggleFavorite(lokasi)
            },
            onItemClick = { lokasi ->
                showDetailLokasi(lokasi)
            }
        )
        binding.rvLokasi.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLokasi.adapter = adapter

        // Search
        binding.etSearchLokasi.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s.toString().lowercase()
                applyFilter()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // City Selection Chips
        binding.chipGroupCity.setOnCheckedStateChangeListener { _, checkedIds ->
            activeCity = when {
                checkedIds.contains(R.id.chip_city_samarinda) -> "Samarinda"
                else -> "Balikpapan"
            }
            applyFilter()
        }

        // Activity Type Filter chips
        binding.chipGroupLokasi.setOnCheckedStateChangeListener { _, checkedIds ->
            activeFilter = when {
                checkedIds.contains(R.id.chip_lokasi_lari)    -> "Track Lari"
                checkedIds.contains(R.id.chip_lokasi_jogging) -> "Jogging"
                checkedIds.contains(R.id.chip_lokasi_gym)     -> "Gym"
                checkedIds.contains(R.id.chip_lokasi_trail)   -> "Trail Run"
                else -> "Semua"
            }
            applyFilter()
        }

        checkLocationPermission()
        applyFilter()
    }

    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                getCurrentLocation()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }
    }

    private fun getCurrentLocation() {
        try {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location: Location? ->
                    location?.let {
                        userLocation = it
                        calculateDistances()
                    }
                }
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun calculateDistances() {
        val userLoc = userLocation ?: return
        
        DataRepository.lokasiList.forEach { lokasi ->
            val destLoc = Location("").apply {
                latitude = lokasi.latitude
                longitude = lokasi.longitude
            }
            val distanceInMeters = userLoc.distanceTo(destLoc)
            lokasi.jarakMeter = distanceInMeters.toDouble()
            lokasi.jarak = if (distanceInMeters >= 1000) {
                String.format(Locale.US, "%.1f km", distanceInMeters / 1000)
            } else {
                "${distanceInMeters.toInt()} m"
            }
        }
        applyFilter()
    }

    private fun toggleFavorite(lokasi: Lokasi) {
        val idx = DataRepository.lokasiList.indexOfFirst { it.id == lokasi.id }
        if (idx >= 0) {
            DataRepository.lokasiList[idx].isFavorit = !DataRepository.lokasiList[idx].isFavorit
            val msg = if (DataRepository.lokasiList[idx].isFavorit)
                "❤️ ${lokasi.nama} ditambah ke favorit"
            else
                "💔 ${lokasi.nama} dihapus dari favorit"
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            applyFilter()
        }
    }

    private fun showDetailLokasi(lokasi: Lokasi) {
        val dialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val b = BottomSheetDetailLokasiBinding.inflate(layoutInflater)
        dialog.setContentView(b.root)

        with(b) {
            tvDetailNama.text = lokasi.nama
            tvDetailKotaTipe.text = "${lokasi.kota} • ${lokasi.tipe}"
            tvDetailJarak.text = "📍 ${lokasi.jarak} dari lokasi Anda"
            tvDetailDeskripsi.text = lokasi.deskripsi
            tvDetailAlamat.text = lokasi.alamat
            tvDetailIcon.text = lokasi.icon
            
            ivDetailFav.setImageResource(
                if (lokasi.isFavorit) R.drawable.ic_heart_filled else R.drawable.ic_heart
            )

            cgDetailFasilitas.removeAllViews()
            lokasi.fasilitas.forEach { fas ->
                val chip = Chip(requireContext()).apply {
                    text = fas
                    isCheckable = false
                    setChipBackgroundColorResource(R.color.bg_card3)
                    setTextColor(resources.getColor(R.color.text_secondary, null))
                }
                cgDetailFasilitas.addView(chip)
            }

            ivDetailFav.setOnClickListener {
                toggleFavorite(lokasi)
                ivDetailFav.setImageResource(
                    if (lokasi.isFavorit) R.drawable.ic_heart_filled else R.drawable.ic_heart
                )
            }

            btnDetailNavigasi.setOnClickListener {
                val gmmIntentUri = Uri.parse("google.navigation:q=${lokasi.latitude},${lokasi.longitude}")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                
                if (mapIntent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(mapIntent)
                } else {
                    val genericIntentUri = Uri.parse("geo:${lokasi.latitude},${lokasi.longitude}?q=${Uri.encode(lokasi.nama)}")
                    val genericMapIntent = Intent(Intent.ACTION_VIEW, genericIntentUri)
                    if (genericMapIntent.resolveActivity(requireActivity().packageManager) != null) {
                        startActivity(genericMapIntent)
                    } else {
                        Toast.makeText(requireContext(), "Tidak ada aplikasi peta terinstal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun applyFilter() {
        var list: List<Lokasi> = DataRepository.lokasiList
        
        // Filter by City
        list = list.filter { it.kota.equals(activeCity, ignoreCase = true) }

        // Filter by Activity Type
        if (activeFilter != "Semua") {
            list = list.filter { it.tipe.contains(activeFilter, ignoreCase = true) }
        }
        
        // Filter by Search Query
        if (searchQuery.isNotEmpty()) {
            list = list.filter {
                it.nama.lowercase().contains(searchQuery) ||
                it.tipe.lowercase().contains(searchQuery)
            }
        }
        
        // Update Subtitle
        binding.tvSubtitleLokasi.text = "Tempat olahraga di sekitar $activeCity"

        // Sort: favorit di atas, lalu terdekat
        list = list.sortedWith(compareByDescending<Lokasi> { it.isFavorit }.thenBy { it.jarakMeter })
        adapter.updateData(list.toMutableList())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
