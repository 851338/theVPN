package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.welcome

import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseActivity
import com.vpn.unlimitedvpn.proxy.databinding.ActivityWelcomeBinding
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName.NATIVE_PERMISSION
import com.vpn.unlimitedvpn.proxy.presentations.feature.container.ContainerActivity
import com.vpn.unlimitedvpn.proxy.utils.SharePrefUtils
import com.vpn.unlimitedvpn.proxy.widget.launchActivity
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class WelcomeActivity: BaseActivity<ActivityWelcomeBinding>(ActivityWelcomeBinding::inflate) {
    @Inject
    lateinit var sharePref: SharePrefUtils

    override fun initView() {
//        loadNative(
//            remoteKey = NATIVE_PERMISSION,
//            remoteKeySecondary = NATIVE_PERMISSION,
//            adsKeyMain = NATIVE_PERMISSION,
//            adsKeySecondary = NATIVE_PERMISSION,
//            idLayoutNative = R.layout.ads_native_large_button_above,
//            idLayoutShimmer = R.layout.ads_shimmer_large_button_above
//        )

        binding.tvContinue.tap {
            sharePref.isPassPermission = true
            launchActivity(ContainerActivity::class.java)
            finishAffinity()
        }
    }

    override fun dataCollect() {

    }
}