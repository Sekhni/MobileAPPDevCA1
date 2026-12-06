package com.ca1mobileappdev.models

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong

class RentalBusinessList(private val file: File) {
    private val businesses = ArrayList<RentalBusiness>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    fun findAll(): List<RentalBusiness> {
        return businesses
    }

    fun create(business: RentalBusiness) {
        business.validate()
        business.id = lastId.incrementAndGet()
        businesses.add(business)
        save()
    }

    fun update(business: RentalBusiness): Boolean {
        business.validate()

        val foundBusiness = findOne(business.id)
        return if (foundBusiness != null) {
            foundBusiness.name = business.name
            foundBusiness.description = business.description
            foundBusiness.pricePerDay = business.pricePerDay
            foundBusiness.rating = business.rating
            foundBusiness.imageUri = business.imageUri
            foundBusiness.x = business.x
            foundBusiness.y = business.y
            save()
            true
        } else {
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundBusiness = findOne(id)
        return if (foundBusiness != null) {
            businesses.remove(foundBusiness)
            save()
            true
        } else {
            false
        }
    }

    fun findOne(id: Long): RentalBusiness? {
        return businesses.find { b -> b.id == id }
    }

    private fun load() {
        if (!file.exists()) return

        val type = object : TypeToken<ArrayList<RentalBusiness>>() {}.type

        val loaded: ArrayList<RentalBusiness> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        businesses.clear()
        businesses.addAll(loaded)

        lastId.set(businesses.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(businesses))
    }
}