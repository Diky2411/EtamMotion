package com.etamotion.ui

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.etamotion.MainActivity
import com.etamotion.R
import com.etamotion.databinding.FragmentHomeBinding
import com.etamotion.db.DatabaseHelper
import java.util.Calendar
import java.util.Locale

/**
 * HomeFragment - Premium Gen Z Edition
 * Redesigned for dark mode with neon accents.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        setupGreeting()
        loadStats()
        loadWeeklyChart()
        setupQuickActions()

        // Modern entrance animation
        val slideUp = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up)
        binding.root.startAnimation(slideUp)
    }

    private fun setupGreeting() {
        val prefs = requireContext().getSharedPreferences("etamotion_prefs", Context.MODE_PRIVATE)
        val name = prefs.getString("user_name", "Champ") ?: "Champ"

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greet = when {
            hour < 11 -> "Sup, Champ!"
            hour < 15 -> "Good Day!"
            hour < 19 -> "Good Afternoon!"
            else      -> "Good Evening!"
        }
        binding.tvGreeting.text = greet
        binding.tvUserName.text = name

        val streak = db.getCurrentStreak()
        binding.tvStreakBadge.text = streak.toString()
    }

    private fun loadStats() {
        val (jarak, durasi, kalori) = db.getTodayStats()
        val langkah = (jarak * 1312).toInt()

        // Bind stats to UI
        binding.tvStatJarak.text   = String.format(Locale.US, "%.1f", jarak)
        binding.tvStatDurasi.text  = (durasi / 60).toString()
        binding.tvStatKalori.text  = kalori.toString()
        binding.tvStatLangkah.text = if (langkah >= 1000) String.format(Locale.US, "%.1fk", langkah / 1000f) else langkah.toString()

        // Progress Calculation
        val prefs = requireContext().getSharedPreferences("etamotion_prefs", Context.MODE_PRIVATE)
        val target = prefs.getString("pref_target", "5")?.toDoubleOrNull() ?: 5.0
        val pct = if (target > 0) ((jarak / target) * 100).toInt().coerceAtMost(100) else 0
        
        binding.progressDaily.progress = pct
        binding.tvProgressPct.text = String.format(Locale.US, "%d%%", pct)
        binding.tvProgressDetail.text = String.format(Locale.US, "%.1f km from %.0f km goal", jarak, target)

        updateSmartRecommendation(jarak, target)
    }

    private fun updateSmartRecommendation(jarak: Double, target: Double) {
        val pct = if (target > 0) (jarak / target) * 100 else 0.0
        val orange = ContextCompat.getColor(requireContext(), R.color.neon_orange)
        val green = ContextCompat.getColor(requireContext(), R.color.neon_green)
        
        when {
            jarak >= target -> {
                binding.tvRecoTitle.text = "Goal Reached!"
                binding.tvRecoMessage.text = "Legendary work. Target smashed."
                binding.ivRecoIcon.setImageResource(R.drawable.ic_check_circle)
                binding.ivRecoIcon.setColorFilter(green)
            }
            jarak == 0.0 -> {
                binding.tvRecoTitle.text = "Ready to grind?"
                binding.tvRecoMessage.text = "Zero movement detected today."
                binding.ivRecoIcon.setImageResource(R.drawable.ic_walk)
                binding.ivRecoIcon.setColorFilter(orange)
            }
            pct > 70 -> {
                binding.tvRecoTitle.text = "Almost there!"
                binding.tvRecoMessage.text = "Stay focused. Finishing line is close."
                binding.ivRecoIcon.setImageResource(R.drawable.ic_flame)
                binding.ivRecoIcon.setColorFilter(orange)
            }
            else -> {
                binding.tvRecoTitle.text = "Keep Pushing!"
                binding.tvRecoMessage.text = "Consistent effort leads to results."
                binding.ivRecoIcon.setImageResource(R.drawable.ic_run)
                binding.ivRecoIcon.setColorFilter(orange)
            }
        }
    }

    private fun loadWeeklyChart() {
        val data = db.getWeeklyDistances()
        val total = data.sum()

        if (total > 0.0) {
            binding.weeklyChart.visibility = View.VISIBLE
            binding.layoutWeeklySummary.visibility = View.VISIBLE
            binding.tvWeeklyEmpty.visibility = View.GONE

            val cal = Calendar.getInstance()
            val todayDow = cal.get(Calendar.DAY_OF_WEEK)
            val todayIdx = (todayDow + 5) % 7
            binding.weeklyChart.setData(data, todayIdx)

            val maxVal = data.maxOrNull() ?: 0.0
            val bestDayIdx = data.indexOf(maxVal)
            val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val bestDayName = dayNames[bestDayIdx]

            binding.tvWeeklyTotal.text = String.format(Locale.US, "Total: %.1f km", total)
            binding.tvWeeklyBest.text = "Best day: $bestDayName"
        } else {
            binding.weeklyChart.visibility = View.GONE
            binding.layoutWeeklySummary.visibility = View.GONE
            binding.tvWeeklyEmpty.visibility = View.VISIBLE
        }
    }

    private fun setupQuickActions() {
        binding.btnStartRun.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.nav_tracking)
        }
        binding.btnLatihan.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.nav_latihan)
        }
        binding.btnLokasi.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.nav_lokasi)
        }
        binding.btnMakanan.setOnClickListener {
            (activity as? MainActivity)?.navigateTo(R.id.nav_makanan)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
