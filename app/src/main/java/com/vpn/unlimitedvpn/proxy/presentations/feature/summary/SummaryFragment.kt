package com.vpn.unlimitedvpn.proxy.presentations.feature.summary

import androidx.navigation.fragment.navArgs
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.databinding.FragmentSummaryBinding
import com.vpn.unlimitedvpn.proxy.utils.TimerUtils
import com.vpn.unlimitedvpn.proxy.widget.loadImage
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SummaryFragment: BaseFragment<FragmentSummaryBinding>(FragmentSummaryBinding::inflate) {
    private val args: SummaryFragmentArgs by navArgs()
    @Inject
    lateinit var timerUtils: TimerUtils

    override fun initData() {

    }

    override fun setupView() {
        // Ads disabled
        // loadNativeAll()

        loadImage(binding.ivFlag, args.serverSelectedInfo.flagUrl)
        binding.tvName.text = args.serverSelectedInfo.countryLong
        binding.tvIp.text = args.serverSelectedInfo.ip
        binding.tvTime.text = timerUtils.formatMillisToHms(args.timeRunning)
        binding.ivBack.tap { popBackStack() }
    }

    override fun dataCollect() {

    }
}