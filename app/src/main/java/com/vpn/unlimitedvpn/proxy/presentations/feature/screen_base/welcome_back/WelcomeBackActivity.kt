package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.welcome_back

import com.amazic.library.ads.admob.AdmobApi
import com.amazic.library.ads.app_open_ads.AppOpenManager
import com.amazic.library.ads.callback.AppOpenCallback
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseActivity
import com.vpn.unlimitedvpn.proxy.databinding.ActivityWelcomeBackBinding
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName.NATIVE_WB
import com.vpn.unlimitedvpn.proxy.presentations.feature.container.ContainerActivity
import com.vpn.unlimitedvpn.proxy.widget.launchActivity
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WelcomeBackActivity :
    BaseActivity<ActivityWelcomeBackBinding>(ActivityWelcomeBackBinding::inflate) {

    override fun initView() {
        loadNative(
            remoteKey = NATIVE_WB,
            remoteKeySecondary = NATIVE_WB,
            adsKeyMain = NATIVE_WB,
            adsKeySecondary = NATIVE_WB,
            idLayoutNative = R.layout.ads_native_large_button_above,
            idLayoutShimmer = R.layout.ads_shimmer_large_button_above
        )

        binding.tvContinue.tap {
            finish()
        }
    }

    private fun loadAndShowResumeAds() {
        AppOpenManager.getInstance().loadAndShowResumeAds(
            this,
            AdmobApi.getInstance().getListIDByName(RemoteName.RESUME_WB),
            object : AppOpenCallback() {
                override fun onAdDismissedFullScreenContent() {
                    super.onAdDismissedFullScreenContent()
                    launchActivity(ContainerActivity::class.java)
                    finishAffinity()
                }

                override fun onAdFailedToShowFullScreenContent() {
                    super.onAdFailedToShowFullScreenContent()
                    launchActivity(ContainerActivity::class.java)
                    finishAffinity()
                }

                override fun onAdFailedToLoad() {
                    super.onAdFailedToLoad()
                    launchActivity(ContainerActivity::class.java)
                    finishAffinity()
                }
            },
            RemoteName.RESUME_WB
        )
    }

    override fun dataCollect() {

    }

    override fun handleOnBackPressed() {

    }
}