package com.fooddelivery.android_app.data.model

import com.fooddelivery.android_app.data.model.MenuItemDto

data class CartItem(
    val menuItem: MenuItemDto,
    var quantity: Int = 1
) {
    val totalPrice: Double
        get() = menuItem.price * quantity
}