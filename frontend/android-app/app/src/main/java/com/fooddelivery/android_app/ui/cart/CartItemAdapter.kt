package com.fooddelivery.android_app.ui.cart

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fooddelivery.android_app.R
import com.fooddelivery.android_app.data.model.CartItem
import com.fooddelivery.android_app.util.CartManager

class CartItemAdapter(
    private var items: MutableList<CartItem>,
    private val onItemChanged: () -> Unit
) : RecyclerView.Adapter<CartItemAdapter.ViewHolder>() {

    fun getItems(): List<CartItem> = items.toList()

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvPrice: TextView = view.findViewById(R.id.tvPrice)
        val btnMinus: Button = view.findViewById(R.id.btnMinus)
        val tvQuantity: TextView = view.findViewById(R.id.tvQuantity)
        val btnPlus: Button = view.findViewById(R.id.btnPlus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.menuItem.name
        holder.tvPrice.text = "Цена: ${item.totalPrice} ₽"
        holder.tvQuantity.text = item.quantity.toString()

        holder.btnMinus.setOnClickListener {
            if (item.quantity > 1) {
                item.quantity--
            } else {
                items.removeAt(position)
            }
            notifyDataSetChanged()
            onItemChanged()
        }

        holder.btnPlus.setOnClickListener {
            item.quantity++
            notifyDataSetChanged()
            onItemChanged()
        }
    }

    override fun getItemCount() = items.size
}