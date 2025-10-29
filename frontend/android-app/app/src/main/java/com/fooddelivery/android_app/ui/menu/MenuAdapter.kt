package com.fooddelivery.android_app.ui.menu

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fooddelivery.android_app.R
import com.fooddelivery.android_app.data.model.MenuItemDto

class MenuAdapter(
    private var items: List<MenuItemDto>,
    private val onAddToCart: (MenuItemDto) -> Unit
) : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvDescription: TextView = view.findViewById(R.id.tvDescription)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnAddToCart: Button = view.findViewById(R.id.btnAddToCart)
    }

    fun updateData(newItems: List<MenuItemDto>) {
        items = newItems.toMutableList()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_menu, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvDescription.text = item.description
        holder.tvPrice.text = "${item.price} ₽"

        holder.btnAddToCart.setOnClickListener {
            onAddToCart(item)
        }
    }

    override fun getItemCount() = items.size
}