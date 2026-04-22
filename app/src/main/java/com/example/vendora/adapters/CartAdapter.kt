package com.example.vendora.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.database.CartItem

class CartAdapter(private var list: List<CartItem>) :
    RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(val view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_premium, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        val name = holder.view.findViewById<TextView>(R.id.tvProductName)
        val subtotal = holder.view.findViewById<TextView>(R.id.tvSubtotal)
        val quantity = holder.view.findViewById<TextView>(R.id.tvQuantity)

        name.text = item.product.name
        quantity.text = item.quantity.toString()  // Decimal will display automatically
        val total = item.quantity * item.product.sellingPrice
        subtotal.text = "Subtotal: USD $total"
    }

    @SuppressLint("NotifyDataSetChanged")
    fun update(newList: List<CartItem>) {
        list = newList
        notifyDataSetChanged()
    }
}