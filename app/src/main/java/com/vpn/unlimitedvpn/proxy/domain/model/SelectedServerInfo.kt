package com.vpn.unlimitedvpn.proxy.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SelectedServerInfo(
    val ip: String,
    val flagUrl: String,
    val countryLong: String,
    val openVpnConfigBase64: String,
): Parcelable