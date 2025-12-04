package com.vpn.unlimitedvpn.proxy.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class VpnGateServerDomain(
    val hostName: String,
    val ip: String,
    val flagUrl: String,
    val ping: Int,
    val countryLong: String,
    val countryShort: String,
    val openVpnConfigBase64: String,
    val isSelected: Boolean = false,
    val isViewedReward: Boolean = false
): Parcelable {
    fun toSelectedServerInfo() : SelectedServerInfo {
        return SelectedServerInfo(
            ip = ip,
            flagUrl = flagUrl,
            countryLong = countryLong,
            openVpnConfigBase64 = openVpnConfigBase64
        )
    }
}