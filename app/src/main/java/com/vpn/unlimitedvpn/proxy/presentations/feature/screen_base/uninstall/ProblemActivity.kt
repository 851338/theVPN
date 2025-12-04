package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.uninstall

import com.vpn.unlimitedvpn.proxy.base.BaseActivity
import com.vpn.unlimitedvpn.proxy.databinding.ActivityProblemBinding
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.presentations.feature.container.ContainerActivity
import com.vpn.unlimitedvpn.proxy.widget.launchActivity
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProblemActivity : BaseActivity<ActivityProblemBinding>(ActivityProblemBinding::inflate) {
    override fun initView() {
        binding.apply {
            listOf(tvExplore, tvTryAgain, noUninstall, ivBack).forEachIndexed { int, button ->
                button.tap {
                    when (int) {
                        0 -> logEvent(EventName.uninstall_explore_click)
                        1 -> logEvent(EventName.uninstall_try_again_click)
                        2 -> logEvent(EventName.dontuninstall_click)
                    }
                    launchActivity(ContainerActivity::class.java)
                    finishAffinity()
//                    if (SystemUtils.haveNetworkConnection(this@ProblemActivity)){
//                        launchActivity(ContainerActivity::class.java)
//                        finishAffinity()
//                    } else {
//                        launchActivity(Bundle().apply {
//                            putString(SCREEN, SPLASH_ACTIVITY)
//                        }, NoInternetActivity::class.java)
//                    }
                }
            }
            stillUninstall.tap {
                logEvent(EventName.still_want_uninstall_click)
                launchActivity(UninstallActivity::class.java)
            }
        }
    }

    override fun dataCollect() {

    }

}