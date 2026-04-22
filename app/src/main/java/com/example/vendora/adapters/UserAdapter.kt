package com.example.vendora.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vendora.R
import com.example.vendora.entities.User

class UserAdapter(
    private val list: MutableList<User>,
    private val onDeleteClick: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.ViewHolder>() {

    class ViewHolder(val view: View) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val user = list[position]

        holder.view.findViewById<TextView>(R.id.tvName).text = user.name
        holder.view.findViewById<TextView>(R.id.tvRole).text =
            "${user.role} | ${user.email}"

        holder.view.findViewById<ImageButton>(R.id.btnDelete).setOnClickListener {
            onDeleteClick(user)
        }
    }
}