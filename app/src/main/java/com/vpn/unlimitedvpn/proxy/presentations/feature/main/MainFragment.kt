package com.vpn.unlimitedvpn.proxy.presentations.feature.main

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.VpnService
import android.os.Bundle
import android.os.RemoteException
import android.util.Base64
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.amazic.library.ads.admob.Admob
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.constants.Constants
import com.vpn.unlimitedvpn.proxy.constants.Constants.VpnStateConnect.AUTH
import com.vpn.unlimitedvpn.proxy.constants.Constants.VpnStateConnect.CONNECTED
import com.vpn.unlimitedvpn.proxy.constants.Constants.VpnStateConnect.DISCONNECTED
import com.vpn.unlimitedvpn.proxy.constants.Constants.VpnStateConnect.WAIT
import com.vpn.unlimitedvpn.proxy.databinding.FragmentMainBinding
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.RewardDialog
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.WarningPermissionDialogFragment
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.ServerLocationUiState
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.ServerLocationViewModel
import com.vpn.unlimitedvpn.proxy.utils.SharePrefUtils
import com.vpn.unlimitedvpn.proxy.utils.SystemUtils
import com.vpn.unlimitedvpn.proxy.utils.TimerUtils
import com.vpn.unlimitedvpn.proxy.widget.callMultiplePermissions
import com.vpn.unlimitedvpn.proxy.widget.finishAffinity
import com.vpn.unlimitedvpn.proxy.widget.getParcelableCompat
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.launchAndRepeatWhenViewStarted
import com.vpn.unlimitedvpn.proxy.widget.launchForResult
import com.vpn.unlimitedvpn.proxy.widget.loadImage
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.registerStartForResult
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.toast
import com.vpn.unlimitedvpn.proxy.widget.visible
import dagger.hilt.android.AndroidEntryPoint
import de.blinkt.openvpn.OpenVpnApi
import de.blinkt.openvpn.core.OpenVPNService
import de.blinkt.openvpn.core.OpenVPNThread
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainFragment : BaseFragment<FragmentMainBinding>(FragmentMainBinding::inflate) {
    private val serverLocationViewModel: ServerLocationViewModel by activityViewModels()
    private lateinit var startVpnLauncherForResult: ActivityResultLauncher<Intent>
    private val callNotificationPermission = callMultiplePermissions {}

    @Inject
    lateinit var timerUtils: TimerUtils

    private var timerJob: Job ?= null
    private var timeOutJob: Job ?= null

    private var isTimerRunning = false
    private var totalDurationCurrent = 0L

    @Inject
    lateinit var sharePrefUtils: SharePrefUtils

    companion object {
        private var isViewedRewardAllDisconnect = false
    }

    private val durationAndSpeedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            updateDownloadAndUploadSpeed(
                byteDownload = intent.getStringExtra("byteIn"),
                byteUpload = intent.getStringExtra("byteOut")
            )

            val duration = intent.getStringExtra("duration")

            if (duration != null) {
                if (!isTimerRunning) {
                    isTimerRunning = true
                    updateTimer(duration)
                }
            } else {
                isTimerRunning = false
                cancelTimer()
            }
        }
    }

    private val stateVpnReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            val newState = intent.getStringExtra("state")?.trim() ?: return
            setStateVpn(newState)
            if (newState == CONNECTED) {
                goToConnectSuccessful()
            }
        }
    }

    private fun setStateVpn(state: String?) {
        binding.apply {
            when (state) {
                DISCONNECTED -> {
                    lavConnecting.gone()
                    lavConnected.gone()
                    tvTime.gone()
                    ivReward.gone()
                    ivStateConnect.visible()
                    ivStateConnect.setImageResource(R.drawable.ic_connect)
                    tvState.text = getString(R.string.disconnected)
                    cancelTimeOutJob()
                }

                CONNECTED -> {
                    lavConnecting.gone()
                    lavConnected.visible()
                    ivStateConnect.visible()
                    tvTime.visible()
                    ivStateConnect.setImageResource(R.drawable.ic_disconnect)
                    ivReward.isVisible = sharePrefUtils.isUseRewardDisconnect() && !isViewedRewardAllDisconnect
                    tvState.text = getString(R.string.connected)
                    cancelTimeOutJob()
                }

                WAIT, AUTH -> {
                    lavConnecting.visible()
                    lavConnected.gone()
                    ivStateConnect.gone()
                    ivReward.gone()
                    tvTime.gone()
                    tvState.text = getString(R.string.connecting)
                    startCheckTimeOutJob()
                }
            }
        }
    }

    private fun startCheckTimeOutJob() {
        timeOutJob = viewLifecycleOwner.lifecycleScope.launch {
            delay(20_000L)
            handleTimeOutConnect()
        }
    }

    private fun cancelTimeOutJob() {
        timeOutJob?.cancel()
    }

    private fun handleTimeOutConnect() {
        stopVpnService()
        goToConnectFail()
    }

    private fun updateDownloadAndUploadSpeed(byteDownload: String?, byteUpload: String?) {
        binding.apply {
            tvSpeedDownload.text = byteDownload ?: "..."
            tvSpeedUpload.text = byteUpload ?: "..."
        }
    }

    override fun initData() {
        loadReward(adsKey = RemoteName.REWARDED_SERVER, remoteKey = RemoteName.REWARDED_DISCONNECT)
        loadReward(RemoteName.REWARDED_ALL)

        startVpnLauncherForResult = registerStartForResult { isOk ->
            if (isOk) {
                when (val uiState = serverLocationViewModel.uiState.value) {
                    is ServerLocationUiState.Success -> {
                        uiState.selectedServerInfo?.let {
                            startVpnService(it)
                        } ?: toast(getString(R.string.cannot_get_server))
                    }

                    else -> toast(getString(R.string.cannot_get_server))
                }
            } else {
                toast(getString(R.string.permission_is_denied))
            }
        }

        setFragmentResultListener(Constants.RequestKey.PICK_SERVER_RESULT) { requestKey, bundle ->
            if (requestKey == Constants.RequestKey.PICK_SERVER_RESULT) {
                val selectedServerInfo = bundle.getParcelableCompat<SelectedServerInfo>(Constants.BundleKey.SELECTED_SERVER_DOMAIN)
                selectedServerInfo?.let {
                    if (stopVpnService()) {
                        toast(getString(R.string.disconnect_successfully))
                        prepareVpnService(it)
                    } else toast(getString(R.string.disconnect_failed))
                }
            }
        }
    }

    override fun setupView() {
        // Ads disabled
        // loadNativeAll()

        setStateVpn(OpenVPNService.status ?: DISCONNECTED)
        binding.apply {
            llMoreLocation.tap { goToSelectServerLocation() }
            ivSettings.tap { goToSetting() }
            ivStateConnect.tap {
                when (val uiState = serverLocationViewModel.uiState.value) {
                    is ServerLocationUiState.Success -> {
                        if (isRunningVpnService()) {
                            if (sharePrefUtils.isUseRewardDisconnect() && !isViewedRewardAllDisconnect) {
                                RewardDialog(
                                    isUseButtonRewardAll = Admob.getInstance().checkCondition(
                                        requireContext(),
                                        RemoteName.REWARDED_ALL
                                    ),
                                    onWatchVideo = {
                                        showReward(
                                            adsKey = RemoteName.REWARDED_DISCONNECT,
                                            remoteKey = RemoteName.REWARDED_DISCONNECT,
                                            isReloadAfterShow = true
                                        ) {
                                            handleClickStopVpn()
                                        }
                                    },
                                    onUnlockAll = {
                                        showReward(
                                            adsKey = RemoteName.REWARDED_ALL,
                                            remoteKey = RemoteName.REWARDED_ALL,
                                            isReloadAfterShow = true
                                        ) {
                                            showReward(
                                                adsKey = RemoteName.REWARDED_ALL,
                                                remoteKey = RemoteName.REWARDED_ALL,
                                                isReloadAfterShow = true
                                            ) {
                                                isViewedRewardAllDisconnect = true
                                                handleClickStopVpn()
                                            }
                                        }
                                    }
                                ).show(childFragmentManager, "RewardDialog")
                            } else {
                                handleClickStopVpn()
                            }
                        } else {
                            if (permissionUtils.isGrantNotificationPermission()) {
                                logEvent(EventName.connect_click)
                                uiState.selectedServerInfo?.let {
                                    prepareVpnService(it)
                                } ?: run {
                                    goToSelectServerLocation()
                                }
                            } else {
                                if (permissionUtils.canShowAllListPermissionDialogSystem(arrayOf(Constants.NOTIFICATION_PERMISSION))) {
                                    WarningPermissionDialogFragment().show(childFragmentManager, javaClass.name)
                                } else {
                                    callNotificationPermission.launch(arrayOf(Constants.NOTIFICATION_PERMISSION))
                                }
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
    }

    override fun dataCollect() {
        launchAndRepeatWhenViewStarted({
            serverLocationViewModel.uiState.collect {
                when (it) {
                    is ServerLocationUiState.Success -> {
                        binding.apply {
                            it.selectedServerInfo?.let { server ->
                                ivFlags.visible()
                                loadImage(ivFlags, server.flagUrl)
                                tvName.text = server.countryLong
                            } ?: run {
                                ivFlags.gone()
                                tvName.text = getString(R.string.view_all_servers)
                            }
                        }
                    }

                    else -> Unit
                }
            }
        })
    }

    private fun handleClickStopVpn() {
        logEvent(EventName.disconnect_click)
        if (stopVpnService()) {
            toast(getString(R.string.disconnect_successfully))
            goToSummary()
        }
        else toast(getString(R.string.disconnect_failed))
    }

    private fun prepareVpnService(selectedServerInfo: SelectedServerInfo) {
        if (isRunningVpnService()) {
            if (stopVpnService()) toast(getString(R.string.disconnect_successfully))
            else toast(getString(R.string.disconnect_failed))
        }
        val intent = VpnService.prepare(requireContext())
        if (intent != null) {
            val option = Bundle().apply {
                putParcelable(Constants.IntentKeys.SELECTED_SERVER_DOMAIN, selectedServerInfo)
            }
            launchForResult(startVpnLauncherForResult, intent, option)
        } else {
            startVpnService(selectedServerInfo)
        }
    }

    fun isRunningVpnService(): Boolean = SystemUtils.isServiceRunning(requireContext(), OpenVPNService::class.java)

    private fun startVpnService(selectedServerInfo: SelectedServerInfo) {
        try {
            val raw = Base64.decode(selectedServerInfo.openVpnConfigBase64, Base64.DEFAULT)
            var conf = String(raw, Charsets.UTF_8)

            OpenVpnApi.startVpn(
                requireContext(),
                conf,
                selectedServerInfo.countryLong,
                "vpn", "vpn"
            )
        } catch (e: IllegalArgumentException) {
            Log.e("startVpnService", "IllegalArgumentException: ${e.message}", e)
        } catch (e: RemoteException) {
            Log.e("startVpnService", "RemoteException: ${e.message}", e)
        }
    }

    fun stopVpnService(): Boolean {
        try {
            OpenVPNThread.stop()
            return true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }

    private fun updateTimer(hms: String) {
        totalDurationCurrent = timerUtils.parseHmsToMillis(hms)
        timerJob = viewLifecycleOwner.lifecycleScope.launch {
            while (isActive) {
                totalDurationCurrent += 1000
                binding.tvTime.text = timerUtils.formatMillisToHms(totalDurationCurrent)
                delay(1000)
            }
        }
    }

    private fun goToConnectFail() {
        loadAndShowInterAll {
            safeNavigate(MainFragmentDirections.actionMainFragmentToConnectFailFragment())
        }
    }

    private fun goToConnectSuccessful() {
        when (val uiState = serverLocationViewModel.uiState.value) {
            is ServerLocationUiState.Success -> {
                if (uiState.selectedServerInfo != null) {
                    loadAndShowInterAll {
                        safeNavigate(
                            MainFragmentDirections.actionMainFragmentToConnectSuccessfulFragment(
                                serverSelectedInfo = uiState.selectedServerInfo,
                                timeRunning = 0L
                            )
                        )
                    }
                }
            }
            else -> Unit
        }
    }

    private fun goToSummary() {
        when (val uiState = serverLocationViewModel.uiState.value) {
            is ServerLocationUiState.Success -> {
                if (uiState.selectedServerInfo != null) {
                    if (sharePrefUtils.isUseRewardDisconnect() || !isViewedRewardAllDisconnect) {
                        safeNavigate(
                            MainFragmentDirections.actionMainFragmentToSummaryFragment(
                                serverSelectedInfo = uiState.selectedServerInfo,
                                timeRunning = totalDurationCurrent
                            )
                        )                    } else {
                        loadAndShowInterAll {
                            safeNavigate(
                                MainFragmentDirections.actionMainFragmentToSummaryFragment(
                                    serverSelectedInfo = uiState.selectedServerInfo,
                                    timeRunning = totalDurationCurrent
                                )
                            )
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    private fun goToSelectServerLocation() {
        logEvent(EventName.server_location_click)
        // Ads disabled - directly execute callback
        // loadAndShowInterAll {
            safeNavigate(MainFragmentDirections.actionMainFragmentToServerLocationFragment())
        // }
    }

    private fun goToSetting() {
        logEvent(EventName.setting_click)
        safeNavigate(MainFragmentDirections.actionMainFragmentToSettingFragment())
    }

    private fun cancelTimer() {
        timerJob?.cancel()
    }

    override fun onResume() {
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(stateVpnReceiver, IntentFilter("connectionState"))
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(durationAndSpeedReceiver, IntentFilter("connectionState"))
        super.onResume()
    }

    override fun onPause() {
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(stateVpnReceiver)
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(durationAndSpeedReceiver)
        isTimerRunning = false
        super.onPause()
    }

    override fun onDestroyView() {
        cancelTimer()
        cancelTimeOutJob()
        super.onDestroyView()
    }

    override fun onDestroy() {
        timerJob = null
        timeOutJob = null
        super.onDestroy()
    }

    override fun handleOnBackPressed(): Boolean {
        finishAffinity()
        return true
    }
}