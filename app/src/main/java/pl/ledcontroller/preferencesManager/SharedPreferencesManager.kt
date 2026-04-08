package pl.ledcontroller.preferencesManager
import android.content.Context
import android.content.SharedPreferences
import java.util.UUID

/**
 * Klasa zarządzająca preferencjami aplikacji
 */
class SharedPreferencesManager private constructor(context: Context) {

    enum class Theme {
        LIGHT, DARK
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "app_preferences"
        private const val KEY_SERVICE_UUID = "service_uuid"
        private const val KEY_RX_UUID = "rx_uuid"
        private const val KEY_THEME = "app_theme"

        @Volatile
        private var instance: SharedPreferencesManager? = null

        fun getInstance(context: Context): SharedPreferencesManager {
            return instance ?: synchronized(this) {
                instance ?: SharedPreferencesManager(context.applicationContext).also { instance = it }
            }
        }
    }

    fun getOrGenerateServiceUUID(): String {
        if (!prefs.contains(KEY_SERVICE_UUID)) {
            val uuid = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_SERVICE_UUID, uuid).apply()
            return uuid
        }

        return prefs.getString(KEY_SERVICE_UUID, "") ?: ""
    }

    fun getOrGenerateRxUUID(): String {
        if (!prefs.contains(KEY_RX_UUID)) {
            val uuid = UUID.randomUUID().toString()
            prefs.edit().putString(KEY_RX_UUID, uuid).apply()
            return uuid
        }

        return prefs.getString(KEY_RX_UUID, "") ?: ""
    }

    fun saveTheme(theme: Theme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun getTheme(): Theme {
        val themeName = prefs.getString(KEY_THEME, Theme.LIGHT.name)
        return try {
            Theme.valueOf(themeName ?: Theme.LIGHT.name)
        } catch (e: IllegalArgumentException) {
            Theme.LIGHT
        }
    }

    fun clearAllPreferences() {
        prefs.edit().clear().apply()
    }
}