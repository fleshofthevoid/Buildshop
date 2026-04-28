package com.example.buildstore

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.util.Calendar

class RegisterActivity : AppCompatActivity() {
    private lateinit var preferences: StorePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        preferences = StorePreferences(this)

        val firstNameInput = findViewById<EditText>(R.id.etFirstName)
        val lastNameInput = findViewById<EditText>(R.id.etLastName)
        val birthDateInput = findViewById<EditText>(R.id.etBirthDate)
        val emailInput = findViewById<EditText>(R.id.etEmail)
        val loginInput = findViewById<EditText>(R.id.etLogin)
        val passwordInput = findViewById<EditText>(R.id.etPassword)
        val confirmPasswordInput = findViewById<EditText>(R.id.etConfirmPassword)

        birthDateInput.setOnClickListener {
            showDatePicker { birthDateInput.setText(it) }
        }

        findViewById<MaterialButton>(R.id.btnRegister).setOnClickListener {
            val firstName = firstNameInput.text.toString().trim()
            val lastName = lastNameInput.text.toString().trim()
            val birthDate = birthDateInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val login = loginInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            when {
                listOf(firstName, lastName, birthDate, email, login, password, confirmPassword).any { it.isBlank() } ->
                    toast("Заповніть усі поля.")
                !email.contains("@") || !email.contains(".") ->
                    toast("Вкажіть коректний email.")
                password.length < 6 ->
                    toast("Пароль має містити щонайменше 6 символів.")
                password != confirmPassword ->
                    toast("Паролі не співпадають.")
                else -> {
                    preferences.saveUser(
                        UserProfile(
                            firstName = firstName,
                            lastName = lastName,
                            birthDate = birthDate,
                            email = email,
                            login = login,
                            password = password
                        )
                    )
                    preferences.setAuthorized(false)
                    toast("Реєстрація завершена. Тепер увійдіть у профіль.")
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
        }
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                onDateSelected(String.format("%02d.%02d.%d", dayOfMonth, month + 1, year))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
