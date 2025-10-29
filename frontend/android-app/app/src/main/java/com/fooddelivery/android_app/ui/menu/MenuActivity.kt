package com.fooddelivery.android_app.ui.menu

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fooddelivery.android_app.R
import com.fooddelivery.android_app.data.api.MenuApiClient
import com.fooddelivery.android_app.data.model.MenuItemDto
import com.fooddelivery.android_app.ui.cart.CartActivity
import com.fooddelivery.android_app.ui.login.LoginActivity
import com.fooddelivery.android_app.util.CartManager
import com.fooddelivery.android_app.util.JwtManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuActivity : AppCompatActivity() {

    private lateinit var jwtManager: JwtManager
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MenuAdapter
    private lateinit var tvTotalPrice: TextView
    private lateinit var btnViewCart: Button

    companion object {
        private const val TAG = "MenuActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        jwtManager = JwtManager(this)
        initViews()
        loadMenu()
        updateCartSummary()
    }

    private fun initViews() {
        recyclerView = findViewById(R.id.recyclerViewMenu)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        btnViewCart = findViewById(R.id.btnViewCart)

        recyclerView.layoutManager = LinearLayoutManager(this)

        btnViewCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }
    }

    private fun loadMenu() {
        adapter = MenuAdapter(emptyList()) { menuItem ->
            CartManager.addToCart(menuItem)
            updateCartSummary()
            Toast.makeText(this@MenuActivity, "Добавлено в корзину", Toast.LENGTH_SHORT).show()
        }

        recyclerView.adapter = adapter

        GlobalScope.launch(Dispatchers.IO) {
            try {
                Log.d("MenuActivity", "Отправляем запрос на /api/menu")
                val response = MenuApiClient.service.getMenu()

                withContext(Dispatchers.Main) {
                    Log.d("MenuActivity", "Код ответа: ${response.code()}")

                    if (response.isSuccessful) {
                        val items = response.body() ?: emptyList()
                        Log.d("MenuActivity", "Получено блюд: ${items.size}")

                        adapter.updateData(items.toMutableList())
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "No body"
                        Log.e("MenuActivity", "Ошибка сервера: ${response.code()} - $errorBody")
                        Toast.makeText(this@MenuActivity, "Ошибка: ${response.message()}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Log.e("MenuActivity", "Исключение: ${e.javaClass.simpleName} - ${e.message}")
                    Toast.makeText(this@MenuActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateCartSummary() {
        val total = CartManager.getTotalPrice()
        tvTotalPrice.text = "Итого: %.2f ₽".format(total)
    }

    override fun onResume() {
        super.onResume()
        updateCartSummary()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                jwtManager.clearToken()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}