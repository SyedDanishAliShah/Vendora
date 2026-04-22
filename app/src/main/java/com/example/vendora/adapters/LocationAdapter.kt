package com.example.vendora.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.entities.Location

class LocationAdapter(private val list: List<Location>) :
    RecyclerView.Adapter<LocationAdapter.ViewHolder>() {

    inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView? = view.findViewById(R.id.tvLocationName)
        val address: TextView? = view.findViewById(R.id.tvLocationAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_location, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val location = list[position]
        holder.name?.text = location.name
        holder.address?.text = location.address
    }
}