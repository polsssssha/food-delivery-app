// LoginActivity.kt
package com.fooddelivery.android_app.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

import com.fooddelivery.android_app.R
import com.fooddelivery.android_app.data.api.ApiClient
import com.fooddelivery.android_app.data.api.MenuApiClient
import com.fooddelivery.android_app.data.model.LoginRequest
import com.fooddelivery.android_app.ui.menu.MenuActivity
import com.fooddelivery.android_app.util.ApiInitializer
import com.fooddelivery.android_app.util.JwtManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var jwtManager: JwtManager

    companion object {
        private const val TAG = "LoginActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        jwtManager = JwtManager(this)

        ApiInitializer.onAppStart(jwtManager)
        
        if (jwtManager.hasToken()) {
            Log.d(TAG, "Токен найден — автоматический переход")
            openMainActivity()
        }

        val editEmail = findViewById<EditText>(R.id.editEmail)
        val editPassword = findViewById<EditText>(R.id.editPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = editEmail.text.toString().trim()
            val password = editPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(email, password)
        }
    }

    private fun loginUser(email: String, password: String) {
        Log.d(TAG, "Попытка входа: $email")

        GlobalScope.launch(Dispatchers.IO) {
            try {
                val response = ApiClient.authService.login(LoginRequest(email, password))

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val token = response.body()?.token
                        if (token != null) {
                            Log.d(TAG, "Успешный ответ, токен получен: $token")

                            jwtManager.saveToken(token)
                            ApiClient.updateToken(token)
                            MenuApiClient.updateToken(token)

                            Toast.makeText(this@LoginActivity, "Успешный вход!", Toast.LENGTH_SHORT).show()
                            openMainActivity()
                        } else {
                            Log.e(TAG, "Токен пустой в ответе")
                            Toast.makeText(this@LoginActivity, "Ошибка: пустой токен", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "No body"
                        Log.e(TAG, "Ошибка сервера: ${response.code()} - $errorBody")
                        Toast.makeText(this@LoginActivity, "Ошибка: ${response.message()}", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Исключение при входе", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Ошибка сети: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun openMainActivity() {
        startActivity(Intent(this, MenuActivity::class.java))
        finish()
    }
}