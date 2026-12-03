package com.ca1mobileappdev

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.ca1mobileappdev.models.AppData
import com.ca1mobileappdev.models.RentalBusiness
import timber.log.Timber

class AddEditActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var priceInput: EditText
    private lateinit var ratingInput: EditText
    private lateinit var imagePreview: ImageView
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText

    private var selectedImageUri: Uri? = null
    private var editingId: Long? = null
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null

    // Must be registered before the activity is started, so it is a property
    // rather than being created inside a click listener.
    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                // Keep access to the document URI for later use, when supported.
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access.
                }

                Timber.d("Image selected uri=$uri")
                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        nameInput = findViewById(R.id.nameInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        priceInput = findViewById(R.id.priceInput)
        ratingInput = findViewById(R.id.ratingInput)
        imagePreview = findViewById(R.id.businessImage)
        xInput = findViewById(R.id.xInput)
        yInput = findViewById(R.id.yInput)

        findViewById<Button>(R.id.pickImageButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                    selectedLatitude?.let {
                        xInput.setText(it.toString())
                    }

                    selectedLongitude?.let {
                        yInput.setText(it.toString())
                    }
                }
            }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            mapPicker.launch(intent)
        }

        findViewById<Button>(R.id.saveButton).setOnClickListener {
            saveBusiness()
        }

        findViewById<Button>(R.id.cancelButton).setOnClickListener {
            finish()
        }

        editingId =
            intent.getLongExtra("id", -1L)
                .takeIf { it != -1L }

        val id = editingId
        if (id != null) {
            findViewById<TextView>(R.id.formTitle)
                .setText(R.string.edit_business_title)

            loadExistingBusiness(id)
        }
    }

    private fun loadExistingBusiness(id: Long) {

        val business = AppData.businesses.findOne(id)

        if (business == null) {
            Toast.makeText(this, "Business not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        nameInput.setText(business.name)
        descriptionInput.setText(business.description)
        priceInput.setText(business.pricePerDay.toString())
        ratingInput.setText(business.rating.toString())
        xInput.setText(business.x.toString())
        yInput.setText(business.y.toString())

        // Restore the saved image, or show a placeholder if there isn't one.
        selectedImageUri = business.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveBusiness() {

        // Number fields must parse before the model can validate them.
        val price = priceInput.text.toString().toDoubleOrNull()
        if (price == null) {
            priceInput.error = "Enter a valid number"
            return
        }

        val rating = ratingInput.text.toString().toDoubleOrNull()
        if (rating == null) {
            ratingInput.error = "Enter a valid number"
            return
        }

        try {
            val business = RentalBusiness(
                id = editingId ?: 0L,
                name = nameInput.text.toString().trim(),
                description = descriptionInput.text.toString().trim(),
                pricePerDay = price,
                rating = rating,
                imageUri = selectedImageUri?.toString(),
                x = xInput.text.toString().toDoubleOrNull() ?: 0.0,
                y = yInput.text.toString().toDoubleOrNull() ?: 0.0
            )

            business.validate()

            if (editingId == null) {
                Timber.d("Creating business name=${business.name}")
                AppData.businesses.create(business)
                Toast.makeText(this, "Business added", Toast.LENGTH_SHORT).show()
            } else {
                Timber.d("Updating business id=${business.id}, name=${business.name}")
                AppData.businesses.update(business)
                Toast.makeText(this, "Business updated", Toast.LENGTH_SHORT).show()
            }

            finish()

        } catch (e: IllegalArgumentException) {
            Timber.w("Validation failed: ${e.message}")
            Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
