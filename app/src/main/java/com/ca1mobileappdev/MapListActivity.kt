package com.ca1mobileappdev

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ca1mobileappdev.models.AppData
import com.ca1mobileappdev.models.RentalBusiness

import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load placemarks
        loadMarkers()
    }

    private fun loadMarkers() {

        val businesses = AppData.businesses.findAll()

        businesses.forEach { business ->

            val position = GeoPoint(
                business.x,
                business.y
            )

            val marker = Marker(mapView)

            marker.position = position
            marker.title = business.name
            marker.snippet = business.description

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { clickedMarker, _ ->

                displayPlace(business)

                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        // Centre map on first placemark
        businesses.firstOrNull()?.let { first ->

            mapView.controller.setZoom(12.0)

            mapView.controller.setCenter(
                GeoPoint(first.x, first.y)
            )
        }

        mapView.invalidate()
    }

    private fun displayPlace(business: RentalBusiness) {

        txtTitle.text = business.name

        txtDescription.text = business.description

        if (business.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(business.imageUri)
            )
        } else {
            imgPlace.setImageDrawable(null)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}
