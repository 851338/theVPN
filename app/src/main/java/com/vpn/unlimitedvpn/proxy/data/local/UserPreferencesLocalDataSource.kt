package com.vpn.unlimitedvpn.proxy.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo
import com.vpn.unlimitedvpn.proxy.widget.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserPreferencesLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val COUNTRY_LONG = stringPreferencesKey("selected_server_country_long")
        val FLAG_URL = stringPreferencesKey("selected_server_flag_url")
        val CONFIG_BASE64 = stringPreferencesKey("selected_server_config_base64")
        val IP = stringPreferencesKey("selected_server_ip")
    }

    fun getSelectedServerInfo(): Flow<SelectedServerInfo?> {
        return context.dataStore.data.map { preferences ->
            val countryLong = preferences[PreferencesKeys.COUNTRY_LONG]
            val flagUrl = preferences[PreferencesKeys.FLAG_URL]
            val configBase64 = preferences[PreferencesKeys.CONFIG_BASE64]
            val ip = preferences[PreferencesKeys.IP]

            if (ip.isNullOrBlank() || countryLong.isNullOrBlank() || configBase64.isNullOrBlank() || flagUrl.isNullOrBlank()) {
                null
            } else {
                SelectedServerInfo(
                    ip = ip,
                    countryLong = countryLong,
                    flagUrl = flagUrl,
                    openVpnConfigBase64 = configBase64
                )
            }
        }
    }

    suspend fun saveSelectedServerInfo(serverSelected: SelectedServerInfo) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IP] = serverSelected.ip
            preferences[PreferencesKeys.COUNTRY_LONG] = serverSelected.countryLong
            preferences[PreferencesKeys.FLAG_URL] = serverSelected.flagUrl
            preferences[PreferencesKeys.CONFIG_BASE64] = serverSelected.openVpnConfigBase64
        }
    }
}