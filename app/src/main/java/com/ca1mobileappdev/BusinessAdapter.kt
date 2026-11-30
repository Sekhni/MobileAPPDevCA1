package com.ca1mobileappdev

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ca1mobileappdev.models.RentalBusiness

class BusinessAdapter(
    private var businesses: List<RentalBusiness>,
    private val listener: OnBusinessListener
) : RecyclerView.Adapter<BusinessAdapter.BusinessViewHolder>() {

    class BusinessViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val nameText: TextView =
            itemView.findViewById(R.id.nameText)

        val descriptionText: TextView =
            itemView.findViewById(R.id.descriptionText)

        val detailsText: TextView =
            itemView.findViewById(R.id.detailsText)

        val businessImage: ImageView =
            itemView.findViewById(R.id.businessImage)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BusinessViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_business,
                parent,
                false
            )

        return BusinessViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BusinessViewHolder,
        position: Int
    ) {

        val business = businesses[position]

        holder.nameText.text =
            "${business.id}: ${business.name}"

        holder.descriptionText.text =
            business.description

        holder.detailsText.text =
            "Price: ${business.pricePerDay}, Rating: ${business.rating}"

        val imageUri = business.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.businessImage.setImageURI(imageUri)
        } else {
            holder.businessImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        holder.itemView.setOnClickListener {
            listener.onBusinessClick(business)
        }

        holder.itemView.setOnLongClickListener {
            listener.onBusinessLongClick(business)
        }
    }

    override fun getItemCount(): Int {
        return businesses.size
    }

    fun updateBusinesses(newBusinesses: List<RentalBusiness>) {
        businesses = newBusinesses
        notifyDataSetChanged()
    }
}