package com.ca1mobileappdev.models

import android.content.Context
import java.io.File

object AppData {

    lateinit var businesses: RentalBusinessList
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "place_list.json"
        )

        businesses = RentalBusinessList(file)
    }
}
