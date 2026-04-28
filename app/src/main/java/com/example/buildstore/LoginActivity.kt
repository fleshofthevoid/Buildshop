package com.example.buildstore

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class LoginActivity : AppCompatActivity() {
    private lateinit var preferences: StorePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        preferences = StorePreferences(this)

        val loginInput = findViewById<EditText>(R.id.etLogin)
        val passwordInput = findViewById<EditText>(R.id.etPassword)

        findViewById<MaterialButton>(R.id.btnLogin).setOnClickListener {
            val login = loginInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (login.isBlank() || password.isBlank()) {
                toast("Введіть логін і пароль.")
                return@setOnClickListener
            }

            if (preferences.validateLogin(login, password)) {
                preferences.setAuthorized(true)
                startActivity(Intent(this, MenuActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                })
                finish()
            } else {
                toast("Невірний логін або пароль.")
            }
        }

        findViewById<MaterialButton>(R.id.btnOpenRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
