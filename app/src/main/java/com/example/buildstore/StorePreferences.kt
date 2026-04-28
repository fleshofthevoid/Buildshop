package com.example.buildstore

import android.content.Context
import org.json.JSONArray

class StorePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("build_store_prefs", Context.MODE_PRIVATE)

    fun saveUser(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_FIRST_NAME, profile.firstName)
            .putString(KEY_LAST_NAME, profile.lastName)
            .putString(KEY_BIRTH_DATE, profile.birthDate)
            .putString(KEY_EMAIL, profile.email)
            .putString(KEY_LOGIN, profile.login)
            .putString(KEY_PASSWORD, profile.password)
            .putString(KEY_IMAGE, profile.profileImageBase64)
            .apply()
    }

    fun getUser(): UserProfile? {
        val login = prefs.getString(KEY_LOGIN, null) ?: return null
        return UserProfile(
            firstName = prefs.getString(KEY_FIRST_NAME, "").orEmpty(),
            lastName = prefs.getString(KEY_LAST_NAME, "").orEmpty(),
            birthDate = prefs.getString(KEY_BIRTH_DATE, "").orEmpty(),
            email = prefs.getString(KEY_EMAIL, "").orEmpty(),
            login = login,
            password = prefs.getString(KEY_PASSWORD, "").orEmpty(),
            profileImageBase64 = prefs.getString(KEY_IMAGE, null)
        )
    }

    fun validateLogin(login: String, password: String): Boolean {
        return prefs.getString(KEY_LOGIN, null) == login &&
            prefs.getString(KEY_PASSWORD, null) == password
    }

    fun isAuthorized(): Boolean = prefs.getBoolean(KEY_AUTHORIZED, false)

    fun setAuthorized(value: Boolean) {
        prefs.edit().putBoolean(KEY_AUTHORIZED, value).apply()
    }

    fun loadEditableProducts(): MutableList<String> {
        val raw = prefs.getString(KEY_PRODUCTS, null)
        if (raw.isNullOrBlank()) {
            return defaultProducts().toMutableList()
        }

        val array = JSONArray(raw)
        return MutableList(array.length()) { index -> array.getString(index) }
    }

    fun saveEditableProducts(items: List<String>) {
        val array = JSONArray()
        items.forEach(array::put)
        prefs.edit().putString(KEY_PRODUCTS, array.toString()).apply()
    }

    fun defaultInfoItems(): List<InfoItem> {
        return listOf(
            InfoItem(
                "Цегла",
                "Повнотіла, клінкерна, облицювальна",
                "Цегла підходить для стін, перегородок і декоративного оздоблення. У магазині зручно порівнювати типи, міцність і сферу використання."
            ),
            InfoItem(
                "Труби",
                "ПВХ, поліпропілен, метал",
                "Труби відрізняються тиском, діаметром і призначенням. У цьому розділі покупець бачить, де краще брати варіант для води, опалення чи каналізації."
            ),
            InfoItem(
                "Сухі суміші",
                "Клей, шпаклівка, цемент",
                "Суміші зручно групувати за внутрішніми та зовнішніми роботами. Додатковий опис містить витрату та короткі поради щодо використання."
            ),
            InfoItem(
                "Покрівля",
                "Металочерепиця, бітум, профнастил",
                "Покрівельні матеріали відрізняються вагою, строком служби та складністю монтажу. Деталі в поп-апі допомагають швидко пояснити різницю."
            ),
            InfoItem(
                "Утеплювач",
                "Мінеральна вата, пінопласт, XPS",
                "Для фасадів, підлог і дахів потрібні різні матеріали. Тут можна показати щільність, вологостійкість та теплоізоляційні властивості."
            )
        )
    }

    private fun defaultProducts(): List<String> {
        return listOf(
            "Цегла М100",
            "ПВХ труба 25 мм",
            "Цемент М500",
            "Клей для плитки",
            "Шпаклівка стартова",
            "Мінеральна вата 50 мм",
            "Піноблок 600x200x300",
            "Фарба фасадна біла",
            "Профнастил С8",
            "Металопластикова труба 20 мм"
        )
    }

    companion object {
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
        private const val KEY_BIRTH_DATE = "birth_date"
        private const val KEY_EMAIL = "email"
        private const val KEY_LOGIN = "login"
        private const val KEY_PASSWORD = "password"
        private const val KEY_IMAGE = "profile_image"
        private const val KEY_AUTHORIZED = "authorized"
        private const val KEY_PRODUCTS = "editable_products"
    }
}
