package com.example.free_cals

import android.content.Context

data class HealthStats(
    val height: Float = 181.6f,
    val weight: Float = 205f,
    val age: Int = 26,
    val sex: String = "Male"
)

object HealthStorage {
    fun save(context: Context, stats: HealthStats) {
        context.getSharedPreferences("health_stats", Context.MODE_PRIVATE)
            .edit()
            .putFloat("height", stats.height)
            .putFloat("weight", stats.weight)
            .putInt("age", stats.age)
            .putString("sex", stats.sex)
            .apply()

    }
    fun get(context: Context): HealthStats {
        val defaults = HealthStats()
        val prefs = context.getSharedPreferences("health_stats", Context.MODE_PRIVATE)
        return HealthStats(
            height = prefs.getFloat("height", defaults.height),
            weight = prefs.getFloat("weight", defaults.weight),
            age = prefs.getInt("age", defaults.age),
            sex = prefs.getString("sex", defaults.sex) ?: ""

        )
    }
}