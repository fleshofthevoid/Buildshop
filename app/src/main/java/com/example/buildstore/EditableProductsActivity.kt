package com.example.buildstore

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class EditableProductsActivity : AppCompatActivity() {
    private lateinit var preferences: StorePreferences
    private lateinit var adapter: ProductAdapter
    private lateinit var products: MutableList<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editable_products)
        preferences = StorePreferences(this)
        products = preferences.loadEditableProducts()

        adapter = ProductAdapter(
            items = products,
            onEdit = { index ->
                showProductDialog("Редагування товару", products[index]) { updated ->
                    products[index] = updated
                    saveAndRefresh()
                }
            },
            onDelete = { index ->
                products.removeAt(index)
                saveAndRefresh()
                toast("Товар видалено.")
            }
        )

        findViewById<RecyclerView>(R.id.rvProducts).apply {
            layoutManager = LinearLayoutManager(this@EditableProductsActivity)
            adapter = this@EditableProductsActivity.adapter
        }

        findViewById<FloatingActionButton>(R.id.fabAddProduct).setOnClickListener {
            showProductDialog("Новий товар", "") { product ->
                products.add(0, product)
                saveAndRefresh()
            }
        }
    }

    private fun saveAndRefresh() {
        preferences.saveEditableProducts(products)
        adapter.notifyDataSetChanged()
    }

    private fun showProductDialog(title: String, initialValue: String, onConfirm: (String) -> Unit) {
        val input = EditText(this).apply {
            setText(initialValue)
            setSelection(text.length)
            hint = "Назва товару"
            setPadding(32, 24, 32, 24)
        }

        AlertDialog.Builder(this)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Зберегти") { _, _ ->
                val value = input.text.toString().trim()
                if (value.isNotBlank()) {
                    onConfirm(value)
                } else {
                    toast("Назва не може бути порожньою.")
                }
            }
            .setNegativeButton("Скасувати", null)
            .show()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
