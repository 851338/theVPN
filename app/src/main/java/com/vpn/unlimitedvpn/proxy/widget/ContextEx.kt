package com.vpn.unlimitedvpn.proxy.widget

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.vpn.unlimitedvpn.proxy.firebase.ads.AdsHelper
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "server_preferences")

fun Context.goToSetting(activity: Activity) {
    AdsHelper.disableResume(activity)
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri = Uri.fromParts(
        "package",
        applicationContext.packageName,
        null
    )
    intent.data = uri
    startActivity(intent)
}

fun Context.goToWifiSetting(activity: Activity) {
    AdsHelper.disableResume(activity)
    val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}
