package com.vpn.unlimitedvpn.proxy.utils

import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerUtils @Inject constructor() {
    fun parseHmsToMillis(hms: String): Long {
        val p = hms.split(":")
        if (p.size != 3) return 0
        val h = p[0].toLongOrNull() ?: 0
        val m = p[1].toLongOrNull() ?: 0
        val s = p[2].toLongOrNull() ?: 0
        return (h * 3600 + m * 60 + s) * 1000L
    }

    fun formatMillisToHms(ms: Long): String {
        val totalSec = (ms / 1000).coerceAtLeast(0)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }
}