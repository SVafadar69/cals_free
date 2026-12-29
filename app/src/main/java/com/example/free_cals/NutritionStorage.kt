package com.example.free_cals
import android.content.Context
import java.time.LocalDate


data class NutritionStats(
    val calories: Int = 0,
    val protein: Float = 0f,
    val carbs: Float = 0f,
    val fats: Float = 0f

)

class NutritionStorage(context: Context) {
    private val prefs = context.getSharedPreferences(
        "nutrition_stats", Context.MODE_PRIVATE
    )
    fun get(): NutritionStats {
        val today = LocalDate.now().toString()
        if (prefs.getString("date","") != today) {
            prefs.edit()
                .clear()
                .putString("date", today)
                .apply()
        }
        return NutritionStats(
            calories = prefs.getInt("calories", 0),
            protein = prefs.getFloat("protein", 0f),
            fats = prefs.getFloat("fats", 0f),
            carbs = prefs.getFloat("carbs", 0f)
        )
    }
    fun setCalories(value: Int) {
        get()
        prefs.edit().putInt("calories", value).apply()
    }
    fun setProtein(value: Float) {
        get()
        prefs.edit().putFloat("protein", value).apply()
    }
    fun setCarbs(value: Float) {
        get()
        prefs.edit().putFloat("carbs", value).apply()
    }
    fun setFats(value: Float) {
        get()
        prefs.edit().putFloat("fats", value).apply()
    }

    fun add(nutrition: NutritionStats) {
        val current = get()
        prefs.edit()
            .putInt("calories", current.calories + nutrition.calories)
            .putFloat("protein", current.protein + nutrition.protein)
            .putFloat("fats", current.fats + nutrition.fats)
            .putFloat("carbs", current.carbs + nutrition.carbs)
            .apply()
    }

    fun reset() {
        prefs.edit()
            .clear()
            .putString("date", LocalDate.now().toString())
            .apply()
    }
}

