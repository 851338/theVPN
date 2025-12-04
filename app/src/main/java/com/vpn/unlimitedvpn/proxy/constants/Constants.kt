package com.vpn.unlimitedvpn.proxy.constants

import android.Manifest
import android.content.res.Resources
import android.os.Build

object Constants {
    const val PRIVACY_POLICY =
        "https://amazic.net/Privacy-Policy-270pdf.html"

    const val BASE_URL = "http://www.vpngate.net/"

    object IntentKeys {
        const val SCREEN = "SCREEN"
        const val SPLASH_ACTIVITY = "SplashActivity"
        const val SELECTED_SERVER_DOMAIN = "vpnServerDomain"
    }

    object VpnStateConnect {
        const val DISCONNECTED = "DISCONNECTED"
        const val RECONNECTING = "RECONNECTING"
        const val CONNECTED = "CONNECTED"
        const val WAIT = "WAIT"
        const val AUTH = "AUTH"
        const val NO_NETWORK = "NO_NETWORK"
        const val USER_PAUSE = "USERPAUSE"
    }

    object RequestKey {
        const val PICK_SERVER_RESULT = "pick_server_result"
    }

    object BundleKey {
        const val SELECTED_SERVER_DOMAIN = "SELECTED_SERVER_DOMAIN"
    }

    object Screen {
        val width: Int
            get() = Resources.getSystem().displayMetrics.widthPixels

        val height: Int
            get() = Resources.getSystem().displayMetrics.heightPixels
    }

    val NOTIFICATION_PERMISSION = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.POST_NOTIFICATIONS
    else ""

}