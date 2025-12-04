package com.vpn.unlimitedvpn.proxy.data.remote

import com.vpn.unlimitedvpn.proxy.data.apis.ServerLocationApi
import com.vpn.unlimitedvpn.proxy.data.dto.VpnGateServerDto
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerLocationRemoteDataSource @Inject constructor(private val serverLocationApi: Lazy<ServerLocationApi>) {
    suspend fun getAllData(): List<VpnGateServerDto> {
        val csv = serverLocationApi.get().getVpnCsv().string()
        return parseCsvToDto(csv)
    }

    private fun parseCsvToDto(csv: String): List<VpnGateServerDto> {
        // 1. Tách tất cả dòng, bỏ dòng rỗng
        val allLines = csv
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        if (allLines.isEmpty()) return emptyList()

        // 2. Tìm dòng header: bắt đầu bằng "#HostName"
        val headerLine = allLines.firstOrNull { it.startsWith("#HostName") }
            ?: return emptyList()

        // 3. Lấy header columns, bỏ dấu "#"
        val headerColumns = headerLine
            .removePrefix("#")
            .split(",")

        // Map: "HostName" -> index, "IP" -> index, ...
        val indexByName = headerColumns.withIndex().associate { (i, name) -> name to i }

        fun idx(name: String): Int = indexByName[name] ?: -1

        val hostIdx          = idx("HostName")
        val ipIdx            = idx("IP")
        val pingIdx          = idx("Ping")
        val countryLongIdx   = idx("CountryLong")
        val countryShortIdx  = idx("CountryShort")
        val openVpnConfigIdx = idx("OpenVPN_ConfigData_Base64")

        fun col(cols: List<String>, index: Int): String? =
            if (index in cols.indices && index >= 0) cols[index] else null

        // 4. Data lines = tất cả dòng KHÔNG bắt đầu bằng "*" hoặc "#"
        val dataLines = allLines
            .filter { !it.startsWith("*") && !it.startsWith("#") }

        return dataLines.mapNotNull { line ->
            val cols = line.split(",")

            // Nếu thiếu IP hoặc thiếu config thì bỏ
            if (ipIdx !in cols.indices || openVpnConfigIdx !in cols.indices) return@mapNotNull null

            try {
                VpnGateServerDto(
                    hostName = col(cols, hostIdx),
                    flagUrl = buildFlagUrl(col(cols, countryShortIdx)),
                    ip = col(cols, ipIdx),
                    ping = col(cols, pingIdx),
                    countryLong = col(cols, countryLongIdx),
                    countryShort = col(cols, countryShortIdx),
                    openVpnConfigBase64 = col(cols, openVpnConfigIdx)
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun buildFlagUrl(countryShort: String?): String {
        val code = countryShort?.trim().orEmpty()
        if (code.isEmpty()) return ""
        return "https://www.vpngate.net/images/flags/${code.uppercase()}.png"
    }
}