package com.fooddelivery.android_app.ui.cart

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fooddelivery.android_app.R
import com.fooddelivery.android_app.data.api.ApiClient
import com.fooddelivery.android_app.data.model.CartItem
import com.fooddelivery.android_app.data.model.OrderItemDto
import com.fooddelivery.android_app.data.model.OrderRequest
import com.fooddelivery.android_app.util.CartManager
import kotlinx.coroutines.*

class CartActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CartItemAdapter
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnCheckout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        initViews()
        setupRecyclerView()
        updateTotalPrice()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewCart)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnCheckout = findViewById(R.id.btnCheckout)

        btnCheckout.setOnClickListener {
            if (adapter.getItems().isEmpty()) {
                Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val orderItems = adapter.getItems().map { cartItem ->
                OrderItemDto(
                    menuItemId = cartItem.menuItem.id,
                    quantity = cartItem.quantity
                )
            }
            val orderRequest = OrderRequest(items = orderItems)

            GlobalScope.launch(Dispatchers.IO) {
                try {
                    Log.d("CartActivity", "Отправляем заказ: $orderRequest")

                    val response = ApiClient.orderService.createOrder(orderRequest)

                    withContext(Dispatchers.Main) {
                        Log.d("CartActivity", "Код ответа: ${response.code()}")
                        if (response.isSuccessful) {
                            val body = response.body()
                            Toast.makeText(
                                this@CartActivity,
                                "Заказ №${body?.orderId} оформлен!",
                                Toast.LENGTH_LONG
                            ).show()
                            CartManager.clear()
                            finish()
                        } else {
                            val errorBody = response.errorBody()?.string() ?: "No error body"
                            Log.e("CartActivity", "Ошибка сервера: ${response.code()} - $errorBody")
                            Toast.makeText(
                                this@CartActivity,
                                "Ошибка: ${response.message()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace() // 🔥 Покажет стек вызова
                    withContext(Dispatchers.Main) {
                        Log.e("CartActivity", "Исключение при отправке заказа", e)
                        Toast.makeText(
                            this@CartActivity,
                            "Ошибка сети: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    }

    private fun setupRecyclerView() {
        val cartItems = CartManager.getItems().toMutableList()
        adapter = CartItemAdapter(cartItems) {
            updateTotalPrice()
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun updateTotalPrice() {
        val total = CartManager.getTotalPrice()
        tvTotalPrice.text = "Итого: %.2f ₽".format(total)
    }

    override fun onResume() {
        super.onResume()
        updateTotalPrice()
    }
}