package com.vpn.unlimitedvpn.proxy.utils

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.app.ActivityCompat
import com.vpn.unlimitedvpn.proxy.firebase.ads.AdsHelper
import com.vpn.unlimitedvpn.proxy.constants.Constants
import androidx.core.net.toUri

class PermissionUtils(val activity: Activity?) {
    fun isOverlayPermissionGranted(): Boolean {
        return Settings.canDrawOverlays(activity)
    }

    fun requestOverlayPermission(activity: Activity, requestCode: Int = 1000) {
        AdsHelper.disableResume(activity)
        val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
        intent.data = "package:${activity.packageName}".toUri()
        activity.startActivityForResult(intent, requestCode)
    }

    fun isGrantNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isGrantPermission(Constants.NOTIFICATION_PERMISSION)
        } else {
            true
        }
    }

    fun isGrantPermission(permission: String): Boolean {
        activity?.let {
            return ActivityCompat.checkSelfPermission(
                activity,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
        return false
    }

    fun isGrantMultiplePermissions(permissions: Array<String>): Boolean {
        activity?.let {
            for (permission in permissions) {
                val allow = ActivityCompat.checkSelfPermission(
                    activity,
                    permission
                ) == PackageManager.PERMISSION_GRANTED
                if (!allow) return false
            }
            return true
        }
        return false
    }

    fun canShowPermissionDialogSystem(permission: String): Boolean {
        return if (activity != null)
            ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
        else
            true
    }

    fun canShowAllListPermissionDialogSystem(permissions: Array<String>): Boolean {
        if (activity != null) {
            permissions.forEach { permission ->
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)) {
                    return true
                }
            }
            return false
        } else
            return true
    }

    fun shouldShowRequestPermissionRationale(permissions: String): Boolean {
        if (activity == null)
            return false
        if (!isGrantPermission(permissions)) {
            if (!ActivityCompat.shouldShowRequestPermissionRationale(activity, permissions)) {
                return false
            }
        }
        return true
    }
}