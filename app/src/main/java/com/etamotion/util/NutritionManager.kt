package com.etamotion.util

import android.content.Context
import android.content.SharedPreferences
import com.etamotion.model.DailyNutrition
import com.etamotion.model.Makanan
import java.text.SimpleDateFormat
import java.util.*

class NutritionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("nutrition_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PROTEIN = "key_protein"
        private const val KEY_CARBS = "key_carbs"
        private const val KEY_CALORIES = "key_calories"
        private const val KEY_DATE = "key_date"
    }

    private fun getTodayDate(): String {
        // Use Locale.US to ensure date string consistency
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    /**
     * Checks if the saved date is different from today.
     * If it is, resets all nutrition values to 0 and updates the saved date.
     */
    private fun checkAndResetDaily() {
        val today = getTodayDate()
        val lastDate = prefs.getString(KEY_DATE, "")

        if (lastDate != today) {
            // Using commit() for reset to ensure synchronous update of the memory state
            // before any subsequent reads in the same execution flow.
            prefs.edit().apply {
                putInt(KEY_PROTEIN, 0)
                putInt(KEY_CARBS, 0)
                putInt(KEY_CALORIES, 0)
                putString(KEY_DATE, today)
            }.commit()
        }
    }

    fun getDailyNutrition(): DailyNutrition {
        checkAndResetDaily()
        return DailyNutrition(
            protein = prefs.getInt(KEY_PROTEIN, 0),
            carbs = prefs.getInt(KEY_CARBS, 0),
            calories = prefs.getInt(KEY_CALORIES, 0),
            date = prefs.getString(KEY_DATE, getTodayDate()) ?: getTodayDate()
        )
    }

    fun addNutrition(makanan: Makanan) {
        // Ensure reset check runs before adding new data
        checkAndResetDaily()
        
        val current = getDailyNutrition()
        
        prefs.edit().apply {
            putInt(KEY_PROTEIN, current.protein + makanan.protein)
            putInt(KEY_CARBS, current.carbs + makanan.karbo)
            putInt(KEY_CALORIES, current.calories + makanan.kalori)
        }.apply()
    }
}
