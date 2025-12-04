package com.vpn.unlimitedvpn.proxy.presentations.feature.connect_successful

import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.databinding.FragmentConnectSuccessfulBinding
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.utils.TimerUtils
import com.vpn.unlimitedvpn.proxy.widget.loadImage
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ConnectSuccessfulFragment: BaseFragment<FragmentConnectSuccessfulBinding>(
    FragmentConnectSuccessfulBinding::inflate
) {
    private val args: ConnectSuccessfulFragmentArgs by navArgs()

    @Inject
    lateinit var timerUtils: TimerUtils
    private var timerJob: Job ?= null

    override fun initData() {

    }

    override fun setupView() {
        logEvent(EventName.connect_success_view)
        // Ads disabled
        // loadNativeAll()

        loadImage(binding.ivFlag, args.serverSelectedInfo.flagUrl)
        binding.tvName.text = args.serverSelectedInfo.countryLong
        binding.tvIp.text = args.serverSelectedInfo.ip
        binding.ivBack.tap { popBackStack() }

        var timeRunning = args.timeRunning
        timerJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                timeRunning += 1000
                binding.tvTime.text = timerUtils.formatMillisToHms(timeRunning)
                delay(1000)
            }
        }
    }

    override fun dataCollect() {

    }

    override fun onDestroyView() {
        timerJob?.cancel()
        super.onDestroyView()
    }
}