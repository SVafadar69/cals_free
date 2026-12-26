package com.example.free_cals

import android.content.Context
import java.time.LocalDate


class CaloriesBurned(context: Context) {
    private val preferences = context.getSharedPreferences(
        "daily_calories_burned", Context.MODE_PRIVATE
    )
    fun get(): Int {
        val today = LocalDate.now().toString()
        if (preferences.getString("date", "") != today) {
            preferences.edit()
                .putString("date", today)
                .putInt("calories", 0)
                .apply()
        }
        return preferences.getInt("calories", 0)
    }
    fun add(calories: Int) {
        preferences.edit()
            .putInt("calories", get() + calories)
            .apply()
    }

    fun reset() {
        preferences.edit()
            .putInt("calories", 0)
            .apply()

    }
}
