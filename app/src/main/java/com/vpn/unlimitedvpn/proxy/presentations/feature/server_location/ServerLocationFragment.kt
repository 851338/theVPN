package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import android.os.Bundle
import android.util.Log
import androidx.core.os.bundleOf
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.setFragmentResult
import com.amazic.library.ads.admob.Admob
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.constants.Constants
import com.vpn.unlimitedvpn.proxy.databinding.FragmentServerLocationBinding
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import com.vpn.unlimitedvpn.proxy.firebase.ads.RemoteName
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.firebase.event.ParamName
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.RewardDialog
import com.vpn.unlimitedvpn.proxy.presentations.components.dialogs.WarningPermissionDialogFragment
import com.vpn.unlimitedvpn.proxy.widget.callMultiplePermissions
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.launchAndRepeatWhenViewStarted
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.toast
import com.vpn.unlimitedvpn.proxy.widget.visible
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ServerLocationFragment: BaseFragment<FragmentServerLocationBinding>(
    FragmentServerLocationBinding::inflate
) {
    private val viewModel: ServerLocationViewModel by activityViewModels()
    private val callNotificationPermission = callMultiplePermissions {}

    private val serverLocationAdapter by lazy {
        ServerLocationAdapter(
            onClickExpand = {
                viewModel.updateGroupServer(it)
            },
            onClickServer = {
                if (permissionUtils.isGrantNotificationPermission()) {
                    if (it.isViewedReward || !Admob.getInstance().checkCondition(
                            requireContext(),
                            RemoteName.REWARDED_SERVER
                        )
                    ) {
                        selectServer(it)
                    } else {
                        RewardDialog(
                            isUseButtonRewardAll = Admob.getInstance().checkCondition(
                                requireContext(),
                                RemoteName.REWARDED_ALL
                            ),
                            onWatchVideo = {
                                showReward(
                                    adsKey = RemoteName.REWARDED_SERVER,
                                    remoteKey = RemoteName.REWARDED_SERVER,
                                    isReloadAfterShow = true
                                ) {
                                    viewModel.addIpViewedReward(it.ip)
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
                                        viewModel.setUserViewedRewardAll()
                                    }
                                }
                            }
                        ).show(childFragmentManager, "RewardDialog")
                    }
                } else {
                    if (permissionUtils.canShowAllListPermissionDialogSystem(arrayOf(Constants.NOTIFICATION_PERMISSION))) {
                        WarningPermissionDialogFragment().show(childFragmentManager, javaClass.name)
                    } else {
                        callNotificationPermission.launch(arrayOf(Constants.NOTIFICATION_PERMISSION))
                    }
                }
            }
        )
    }
    
    private fun selectServer(serverDomainLocation: VpnGateServerDomain) {
        logEvent(EventName.location_click, bundle = Bundle().apply {
            putString(ParamName.location_name, serverDomainLocation.countryLong)
        })
        viewModel.updateServerSelected(serverDomainLocation)
        setFragmentResult(
            Constants.RequestKey.PICK_SERVER_RESULT,
            bundleOf(Constants.BundleKey.SELECTED_SERVER_DOMAIN to serverDomainLocation.toSelectedServerInfo())
        )
        popBackStack(R.id.mainFragment)
    }

    override fun initData() {
        loadReward(RemoteName.REWARDED_SERVER)
        loadReward(RemoteName.REWARDED_ALL)
    }

    override fun setupView() {
        logEvent(EventName.server_location_view)
        // Ads disabled
        // loadNativeAll()

        viewModel.updateSearchQuery("")

        binding.apply {
            edSearch.setText("")

            ivBack.tap {
                popBackStack()
            }
            rvLocation.adapter = serverLocationAdapter

            swipeRefresh.setColorSchemeResources(
                R.color.app_color
            )
            swipeRefresh.setOnRefreshListener {
                viewModel.refresh()
            }
            ivClearText.tap {
                hideSoftKeyboard()
                edSearch.setText("")
            }
            edSearch.setText(viewModel.searchQuery.value)
            edSearch.doOnTextChanged { text, _, _, _ ->
                if (text?.toString().isNullOrEmpty()) {
                    ivClearText.gone()
                } else {
                    ivClearText.visible()
                }
                viewModel.updateSearchQuery(text?.toString().orEmpty())
            }
        }
    }

    override fun dataCollect() {
        launchAndRepeatWhenViewStarted({
            viewModel.uiState.collect {
                when (val uiState = it) {
                    ServerLocationUiState.Loading -> binding.swipeRefresh.isRefreshing = true
                    is ServerLocationUiState.Error -> {
                        toast(it.throwable.message.toString())
                        binding.swipeRefresh.isRefreshing = false
                    }
                    is ServerLocationUiState.Success -> {
                        binding.swipeRefresh.isRefreshing = false
                        Log.d("asasasas", "dataCollect: ${uiState.listServerGroup}")
                        serverLocationAdapter.submitList(uiState.listServerGroup)
                        if (uiState.listServerGroup.isEmpty()) {
                            binding.tvEmptyData.visible()
                            binding.rvLocation.gone()
                        } else {
                            binding.tvEmptyData.gone()
                            binding.rvLocation.visible()
                        }
                    }
                }
            }
        })
    }
}