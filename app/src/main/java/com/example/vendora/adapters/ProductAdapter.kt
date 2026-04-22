package com.example.vendora.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.database.ProductWithLocation

class ProductAdapter(
    private var list: List<ProductWithLocation>,
    private val role: String,
    private val onEdit: (ProductWithLocation) -> Unit,
    private val onDelete: (ProductWithLocation) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ViewHolder>() {

    inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvProductName)
        val stock: TextView = view.findViewById(R.id.tvStock)
        val price: TextView = view.findViewById(R.id.tvPrice)
        val location: TextView = view.findViewById(R.id.tvLocation)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val product = list[position]

        // Basic Info
        holder.name.text = product.name
        holder.stock.text = "Stock: ${product.quantity}"
        holder.price.text = "Selling: $${product.sellingPrice}"

        //  Location clearly visible (Client clarity)
        holder.location.text = "Branch: ${product.locationName}"

        // Admin / Manager extra details
        if (role == "Admin" || role == "Manager") {

            val profit = product.sellingPrice - product.buyingPrice

            holder.price.append(
                "\nBuying: $${product.buyingPrice} | Profit: $${profit}"
            )
        }

        // Long press options for non-cashier
        if (role != "Cashier") {
            holder.view.setOnLongClickListener {
                showOptions(holder.view.context, product)
                true
            }
        } else {
            holder.view.setOnLongClickListener(null)
        }
    }

    // ================= EDIT / DELETE MENU =================

    private fun showOptions(context: Context, product: ProductWithLocation) {

        val options = arrayOf("Edit", "Delete")

        AlertDialog.Builder(context)
            .setTitle(product.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> onEdit(product)
                    1 -> onDelete(product)
                }
            }
            .show()
    }

    // ================= UPDATE LIST =================

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<ProductWithLocation>) {
        list = newList
        notifyDataSetChanged()
    }
}