package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.settings

import android.annotation.SuppressLint
import android.content.Intent
import androidx.core.net.toUri
import com.vpn.unlimitedvpn.proxy.BuildConfig
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.constants.Constants
import com.vpn.unlimitedvpn.proxy.databinding.FragmentSettingsBinding
import com.vpn.unlimitedvpn.proxy.firebase.ads.AdsHelper
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.RatingDialogFragment
import com.vpn.unlimitedvpn.proxy.utils.SharePrefUtils
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.launchAndRepeatWhenViewStarted
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.visible
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SettingFragment: BaseFragment<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {
    @Inject
    lateinit var sharePref: SharePrefUtils

    override fun initData() {}

    @SuppressLint("SetTextI18n")
    override fun setupView() {
        logEvent(EventName.setting_view)

        binding.apply {
            tvVersion.text = getString(R.string.version) + " ${BuildConfig.VERSION_NAME}"
            ivBack.tap {
                popBackStack()
            }
            llLanguage.tap {
                logEvent(EventName.setting_language_click)
                safeNavigateParentNav(SettingFragmentDirections.actionSettingFragmentToLanguageFragment())
            }
            llShare.tap {
                logEvent(EventName.setting_share_click)
                AdsHelper.disableResume(requireActivity())
                val intentShare = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                    putExtra(Intent.EXTRA_TEXT, """     ${getString(R.string.app_name)}  https://play.google.com/store/apps/details?id=${requireActivity().packageName}  """.trimIndent())
                }
                startActivity(Intent.createChooser(intentShare, "Share"))
            }
            llRate.tap {
                if (!sharePref.isRated) {
                    val rateDialog = RatingDialogFragment(isFinishActivity = false, onClickRate = {
                        llRate.gone()
                    })
                    rateDialog.show(childFragmentManager, "RatingDialog")
                }
            }
            llPolicy.tap {
                logEvent(EventName.setting_privacy_policy_click)
                AdsHelper.disableResume(requireActivity())
                val browserIntent = Intent(
                    Intent.ACTION_VIEW,
                    Constants.PRIVACY_POLICY.toUri()
                )
                startActivity(browserIntent)
            }
        }

    }

    override fun dataCollect() {
        launchAndRepeatWhenViewStarted({
            binding.apply {
                if (sharePref.isRated) {
                    llRate.gone()
                } else {
                    llRate.visible()
                }
            }
        })
    }
}