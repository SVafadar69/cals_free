package com.example.free_cals

import android.app.SearchManager
import android.content.Intent
import android.widget.Button
import androidx.activity.ComponentActivity
import com.google.firebase.components.Component

fun ComponentActivity.googleSearchScreen() {
    val button = Button(this)
    button.text = "Search Google"

    button.setOnClickListener {
        val intent = Intent(Intent.ACTION_WEB_SEARCH)
        intent.putExtra(SearchManager.QUERY, "Calories in a Junior Bacon Cheeseburger from Wendy's")
        startActivity(intent)
    }
    setContentView(button)
}