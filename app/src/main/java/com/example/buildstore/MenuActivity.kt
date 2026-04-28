package com.example.buildstore

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MenuActivity : AppCompatActivity() {
    private lateinit var greetingView: TextView
    private lateinit var preferences: StorePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)
        preferences = StorePreferences(this)
        greetingView = findViewById(R.id.tvGreeting)

        findViewById<MaterialButton>(R.id.btnListOne).setOnClickListener {
            startActivity(Intent(this, EditableProductsActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnListTwo).setOnClickListener {
            startActivity(Intent(this, InfoCatalogActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnProfile).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnLogout).setOnClickListener {
            preferences.setAuthorized(false)
            startActivity(Intent(this, LoginActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            })
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        val user = preferences.getUser()
        greetingView.text = if (user == null) {
            "Вітаємо у BuildHub"
        } else {
            "Привіт, ${user.firstName} ${user.lastName}!"
        }
    }
}
