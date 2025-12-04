package com.vpn.unlimitedvpn.proxy.data.dto

import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain

data class VpnGateServerDto(
    val hostName: String?,
    val flagUrl: String,
    val ip: String?,
    val ping: String?,
    val countryLong: String?,
    val countryShort: String?,
    val openVpnConfigBase64: String?,
) {
    fun toDomain(): VpnGateServerDomain {
        return VpnGateServerDomain(
            hostName = hostName.orEmpty(),
            flagUrl = flagUrl,
            ip = ip.orEmpty(),
            ping = ping?.toIntOrNull() ?: 0,
            countryLong = countryLong.orEmpty(),
            countryShort = countryShort.orEmpty(),
            openVpnConfigBase64 = openVpnConfigBase64.orEmpty()
        )
    }
}