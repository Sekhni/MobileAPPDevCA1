package com.ca1mobileappdev

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.ca1mobileappdev.models.AppData
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Apply the saved night mode before the screen is created.
        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        applyNightMode(prefs.getBoolean("night_mode", false))

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Timber.plant(Timber.DebugTree())

        val viewBusinessesButton = findViewById<Button>(R.id.viewBusinessesButton)
        val addBusinessButton = findViewById<Button>(R.id.addBusinessButton)
        val mapListButton = findViewById<Button>(R.id.mapListButton)
        val nightModeButton = findViewById<Button>(R.id.nightModeButton)

        viewBusinessesButton.setOnClickListener {
            startActivity(Intent(this, BusinessListActivity::class.java))
        }

        addBusinessButton.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        mapListButton.setOnClickListener {
            startActivity(Intent(this, MapListActivity::class.java))
        }

        // Switch between day and night, and save the choice for next time.
        nightModeButton.setOnClickListener {
            val nightOn = !prefs.getBoolean("night_mode", false)
            prefs.edit().putBoolean("night_mode", nightOn).apply()
            applyNightMode(nightOn)
        }

        AppData.initialize(this)
    }

    private fun applyNightMode(nightOn: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (nightOn) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}