package com.ca1mobileappdev.models

data class RentalBusiness(
    var id: Long = 0L,
    var name: String = "",
    var description: String = "",
    var pricePerDay: Double = 0.0,
    var rating: Double = 0.0,
    var imageUri: String? = null,
    var x: Double = 0.0,
    var y: Double = 0.0
) {
    // Called when saving rather than in init, so the form can be built while
    // the user is still entering values. isFinite() rejects NaN and infinity.
    fun validate() {
        require(name.isNotBlank()) {
            "Name must not be empty."
        }

        require(pricePerDay.isFinite() && pricePerDay >= 0.0) {
            "Price per day must be 0 or more."
        }

        require(rating.isFinite() && rating in 0.0..5.0) {
            "Rating must be between 0 and 5."
        }
    }
}
