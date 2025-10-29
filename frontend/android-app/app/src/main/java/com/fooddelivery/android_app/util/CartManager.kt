package com.fooddelivery.android_app.util

import com.fooddelivery.android_app.data.model.CartItem
import com.fooddelivery.android_app.data.model.MenuItemDto

object CartManager {
    private val cartItems = mutableListOf<CartItem>()

    fun addToCart(menuItem: MenuItemDto) {
        val existing = cartItems.find { it.menuItem.id == menuItem.id }
        if (existing != null) {
            existing.quantity++
        } else {
            cartItems.add(CartItem(menuItem))
        }
    }

    fun removeFromCart(menuItemId: Long) {
        cartItems.removeIf { it.menuItem.id == menuItemId }
    }

    fun updateQuantity(menuItemId: Long, newQuantity: Int) {
        val item = cartItems.find { it.menuItem.id == menuItemId }
        if (item != null && newQuantity > 0) {
            item.quantity = newQuantity
        } else if (newQuantity <= 0) {
            removeFromCart(menuItemId)
        }
    }

    fun getItems(): List<CartItem> = cartItems.toList()
    fun getTotalPrice(): Double = cartItems.sumOf { it.totalPrice }
    fun getItemCount(): Int = cartItems.sumOf { it.quantity }
    fun clear() { cartItems.clear() }
}