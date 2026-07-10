package com.etamotion.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.etamotion.R
import com.etamotion.adapter.LatihanAdapter
import com.etamotion.databinding.FragmentLatihanBinding
import com.etamotion.model.Latihan
import com.etamotion.util.DataRepository

class LatihanFragment : Fragment() {

    private var _binding: FragmentLatihanBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: LatihanAdapter

    private var currentMuscle = "Dada"
    // Keep state per muscle group so progress is preserved when switching tabs
    private val stateMap = mutableMapOf<String, List<Latihan>>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLatihanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = LatihanAdapter(mutableListOf()) {
            updateSummary()
        }
        binding.rvLatihan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLatihan.adapter = adapter

        binding.chipGroupOtot.setOnCheckedStateChangeListener { _, checkedIds ->
            // Save current state
            stateMap[currentMuscle] = adapter.getCurrentData()

            currentMuscle = when {
                checkedIds.contains(R.id.chip_kaki)     -> "Kaki"
                checkedIds.contains(R.id.chip_perut)    -> "Perut"
                checkedIds.contains(R.id.chip_punggung) -> "Punggung"
                checkedIds.contains(R.id.chip_bahu)     -> "Bahu"
                checkedIds.contains(R.id.chip_lengan)   -> "Lengan"
                else -> "Dada"
            }
            loadMuscleGroup()
        }

        loadMuscleGroup()
    }

    private fun loadMuscleGroup() {
        // Restore saved state or get fresh data
        val data = stateMap[currentMuscle]?.toMutableList()
            ?: DataRepository.getLatihanByGrup(currentMuscle).toMutableList()
        adapter.updateData(data)
        updateSummary()
    }

    private fun updateSummary() {
        val allData = adapter.getCurrentData()
        val totalSets = allData.sumOf { it.completedSets }
        val doneExercises = allData.count { it.isSelesai }
        binding.tvTotalSets.text = totalSets.toString()
        binding.tvTotalExercises.text = "$doneExercises/${allData.size}"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
