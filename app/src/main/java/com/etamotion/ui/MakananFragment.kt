package com.etamotion.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.etamotion.R
import com.etamotion.adapter.MakananAdapter
import com.etamotion.databinding.FragmentMakananBinding
import com.etamotion.util.DataRepository
import com.etamotion.util.NutritionManager

class MakananFragment : Fragment() {

    private var _binding: FragmentMakananBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: MakananAdapter
    private lateinit var nutritionManager: NutritionManager
    private var activeFilter = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMakananBinding.inflate(inflater, container, false)
        nutritionManager = NutritionManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateNutritionUI()
        setupRecyclerView()
        setupFilters()

        applyFilter()
    }

    private fun updateNutritionUI() {
        val daily = nutritionManager.getDailyNutrition()
        
        // Update Calories
        binding.tvCaloriesSummary.text = "${daily.calories} / 2200 kcal"
        val calProgress = (daily.calories.toFloat() / 2200 * 100).toInt()
        binding.progressCalories.progress = calProgress

        // Update Protein
        binding.tvProteinSummary.text = "${daily.protein} / 102g"
        val proteinProgress = (daily.protein.toFloat() / 102 * 100).toInt()
        binding.progressProtein.progress = proteinProgress

        // Update Carbs
        binding.tvCarbsSummary.text = "${daily.carbs} / 250g"
        val carbsProgress = (daily.carbs.toFloat() / 250 * 100).toInt()
        binding.progressCarbs.progress = carbsProgress
    }

    private fun setupRecyclerView() {
        adapter = MakananAdapter(mutableListOf()) { makanan ->
            nutritionManager.addNutrition(makanan)
            updateNutritionUI()
            Toast.makeText(requireContext(), "✅ ${makanan.nama} berhasil dicatat!", Toast.LENGTH_SHORT).show()
        }
        binding.rvMakanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMakanan.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupMakanan.setOnCheckedStateChangeListener { _, checkedIds ->
            activeFilter = when {
                checkedIds.contains(R.id.chip_protein)    -> "Protein"
                checkedIds.contains(R.id.chip_karb)       -> "Karbohidrat"
                checkedIds.contains(R.id.chip_preworkout) -> "Pre-workout"
                checkedIds.contains(R.id.chip_recovery)   -> "Recovery"
                else -> "Semua"
            }
            applyFilter()
        }
    }

    private fun applyFilter() {
        val list = if (activeFilter == "Semua") DataRepository.makananList
                   else DataRepository.makananList.filter { it.kategori == activeFilter }
        adapter.updateData(list.toMutableList())
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
