package com.example.buildstore

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.imageview.ShapeableImageView
import java.io.ByteArrayOutputStream
import java.util.Calendar

class ProfileActivity : AppCompatActivity() {
    private lateinit var preferences: StorePreferences
    private lateinit var avatarView: ShapeableImageView
    private lateinit var loginView: TextView
    private lateinit var firstNameInput: EditText
    private lateinit var lastNameInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var birthDateInput: EditText
    private var currentImageBase64: String? = null

    private val galleryPicker = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri ?: return@registerForActivityResult
        currentImageBase64 = uriToBase64(uri)
        renderAvatar(currentImageBase64)
    }

    private val cameraPreview = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        bitmap ?: return@registerForActivityResult
        currentImageBase64 = bitmapToBase64(bitmap)
        renderAvatar(currentImageBase64)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        preferences = StorePreferences(this)

        avatarView = findViewById(R.id.ivAvatar)
        loginView = findViewById(R.id.tvLoginValue)
        firstNameInput = findViewById(R.id.etProfileFirstName)
        lastNameInput = findViewById(R.id.etProfileLastName)
        emailInput = findViewById(R.id.etProfileEmail)
        birthDateInput = findViewById(R.id.etProfileBirthDate)

        birthDateInput.setOnClickListener {
            showDatePicker { birthDateInput.setText(it) }
        }

        findViewById<MaterialButton>(R.id.btnChangePhoto).setOnClickListener {
            choosePhotoSource()
        }

        findViewById<MaterialButton>(R.id.btnSaveProfile).setOnClickListener {
            saveProfile()
        }

        bindProfile()
    }

    private fun bindProfile() {
        val user = preferences.getUser() ?: return
        firstNameInput.setText(user.firstName)
        lastNameInput.setText(user.lastName)
        emailInput.setText(user.email)
        birthDateInput.setText(user.birthDate)
        loginView.text = user.login
        currentImageBase64 = user.profileImageBase64
        renderAvatar(currentImageBase64)
    }

    private fun choosePhotoSource() {
        AlertDialog.Builder(this)
            .setTitle("Оберіть джерело фото")
            .setItems(arrayOf("Камера", "Галерея")) { _, which ->
                if (which == 0) {
                    cameraPreview.launch(null)
                } else {
                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            .show()
    }

    private fun saveProfile() {
        val currentUser = preferences.getUser() ?: return
        val updatedUser = currentUser.copy(
            firstName = firstNameInput.text.toString().trim(),
            lastName = lastNameInput.text.toString().trim(),
            email = emailInput.text.toString().trim(),
            birthDate = birthDateInput.text.toString().trim(),
            profileImageBase64 = currentImageBase64
        )

        if (updatedUser.firstName.isBlank() || updatedUser.lastName.isBlank() || updatedUser.email.isBlank() || updatedUser.birthDate.isBlank()) {
            toast("Поля профілю не можуть бути порожніми.")
            return
        }
        if (!updatedUser.email.contains("@") || !updatedUser.email.contains(".")) {
            toast("Вкажіть коректний email.")
            return
        }

        preferences.saveUser(updatedUser)
        toast("Профіль оновлено.")
    }

    private fun renderAvatar(base64: String?) {
        if (base64.isNullOrBlank()) {
            avatarView.setImageResource(android.R.drawable.ic_menu_camera)
            return
        }

        val bytes = Base64.decode(base64, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        avatarView.setImageBitmap(bitmap)
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
        return Base64.encodeToString(output.toByteArray(), Base64.DEFAULT)
    }

    private fun uriToBase64(uri: Uri): String? {
        return contentResolver.openInputStream(uri)?.use { stream ->
            Base64.encodeToString(stream.readBytes(), Base64.DEFAULT)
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
