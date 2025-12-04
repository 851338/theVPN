package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.permission

import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseActivity
import com.vpn.unlimitedvpn.proxy.constants.Constants
import com.vpn.unlimitedvpn.proxy.databinding.ActivityPermissionBinding
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName.NATIVE_PERMISSION
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.WarningPermissionDialogFragment
import com.vpn.unlimitedvpn.proxy.presentations.feature.container.ContainerActivity
import com.vpn.unlimitedvpn.proxy.utils.SharePrefUtils
import com.vpn.unlimitedvpn.proxy.widget.callMultiplePermissions
import com.vpn.unlimitedvpn.proxy.widget.launchActivity
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PermissionActivity : BaseActivity<ActivityPermissionBinding>(ActivityPermissionBinding::inflate) {
    private val callNotificationPermission = callMultiplePermissions {
        binding.ivSwitch.isChecked = true
        binding.ivSwitch.isEnabled = false
    }

    override fun initView() {
        logEvent(EventName.permission_open)
        loadNative(
            remoteKey = NATIVE_PERMISSION,
            remoteKeySecondary = NATIVE_PERMISSION,
            adsKeyMain = NATIVE_PERMISSION,
            adsKeySecondary = NATIVE_PERMISSION,
            idLayoutNative = R.layout.ads_native_large_button_above,
            idLayoutShimmer = R.layout.ads_shimmer_large_button_above
        )

        binding.ivSwitch.setOnCheckedChangeListener { _, isChecked ->
            logEvent(EventName.permission_allow_click)
            binding.ivSwitch.isEnabled = !isChecked
        }
        binding.ivSwitch.tap {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@tap
            if (permissionUtils.canShowAllListPermissionDialogSystem(arrayOf(Constants.NOTIFICATION_PERMISSION))) {
                binding.ivSwitch.isChecked = false
                WarningPermissionDialogFragment().show(supportFragmentManager, javaClass.name)
            } else {
                callNotificationPermission.launch(arrayOf(Constants.NOTIFICATION_PERMISSION))
            }
        }
        binding.tvContinue.tap {
            logEvent(EventName.permission_continue_click)
            SharePrefUtils(this).isPassPermission = true
            launchActivity(ContainerActivity::class.java)
            finishAffinity()
        }
    }

    override fun dataCollect() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                binding.ivSwitch.isChecked = permissionUtils.isGrantNotificationPermission()
                binding.ivSwitch.isEnabled = !permissionUtils.isGrantNotificationPermission()
                binding.ivSwitch.isClickable = !permissionUtils.isGrantNotificationPermission()
            }
        }
    }

}