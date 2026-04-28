package com.example.buildstore

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class InfoCatalogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_info_catalog)

        val items = StorePreferences(this).defaultInfoItems()
        val infoAdapter = InfoAdapter(items) { item ->
            AlertDialog.Builder(this)
                .setTitle(item.title)
                .setMessage(item.details)
                .setPositiveButton("Закрити", null)
                .show()
        }

        findViewById<RecyclerView>(R.id.rvInfo).apply {
            layoutManager = LinearLayoutManager(this@InfoCatalogActivity)
            adapter = infoAdapter
        }
    }
}
