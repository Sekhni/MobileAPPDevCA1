package com.ca1mobileappdev

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.ca1mobileappdev.models.AppData
import timber.log.Timber

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Timber.plant(Timber.DebugTree())

        val viewBusinessesButton = findViewById<Button>(R.id.viewBusinessesButton)
        val addBusinessButton = findViewById<Button>(R.id.addBusinessButton)
        val mapListButton = findViewById<Button>(R.id.mapListButton)

        viewBusinessesButton.setOnClickListener {
            startActivity(Intent(this, BusinessListActivity::class.java))
        }

        addBusinessButton.setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

        mapListButton.setOnClickListener {
            startActivity(Intent(this, MapListActivity::class.java))
        }

        AppData.initialize(this)
    }
}