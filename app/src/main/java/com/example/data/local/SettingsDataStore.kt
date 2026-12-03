package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AppDefaults
import com.example.domain.AppSettings
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "costos_pro_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DEFAULT_RETAIL_MARKUP = doublePreferencesKey("default_retail_markup")
        val DEFAULT_WHOLESALE_MARKUP = doublePreferencesKey("default_wholesale_markup")
        val CONTACT_INFO = stringPreferencesKey("contact_info")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.DARK)
        AppSettings(
            businessName = prefs[Keys.BUSINESS_NAME] ?: AppDefaults.DEFAULT_BUSINESS_NAME,
            currencyCode = prefs[Keys.CURRENCY_CODE] ?: AppDefaults.DEFAULT_CURRENCY_CODE,
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: AppDefaults.DEFAULT_CURRENCY_SYMBOL,
            defaultRetailMarkup = prefs[Keys.DEFAULT_RETAIL_MARKUP] ?: AppDefaults.DEFAULT_RETAIL_MARKUP,
            defaultWholesaleMarkup = prefs[Keys.DEFAULT_WHOLESALE_MARKUP] ?: AppDefaults.DEFAULT_WHOLESALE_MARKUP,
            contactInfo = prefs[Keys.CONTACT_INFO] ?: "",
            themeMode = themeMode
        )
    }

    suspend fun updateSettings(settings: AppSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.BUSINESS_NAME] = settings.businessName.ifBlank { AppDefaults.DEFAULT_BUSINESS_NAME }
            prefs[Keys.CURRENCY_CODE] = settings.currencyCode.ifBlank { AppDefaults.DEFAULT_CURRENCY_CODE }
            prefs[Keys.CURRENCY_SYMBOL] = settings.currencySymbol.ifBlank { AppDefaults.DEFAULT_CURRENCY_SYMBOL }
            prefs[Keys.DEFAULT_RETAIL_MARKUP] = settings.defaultRetailMarkup.coerceAtLeast(0.0)
            prefs[Keys.DEFAULT_WHOLESALE_MARKUP] = settings.defaultWholesaleMarkup.coerceAtLeast(0.0)
            prefs[Keys.CONTACT_INFO] = settings.contactInfo
            prefs[Keys.THEME_MODE] = settings.themeMode.name
        }
    }
}
