package com.vpn.unlimitedvpn.proxy.presentations.feature.connect_fail

import android.os.RemoteException
import android.util.Base64
import android.util.Log
import androidx.fragment.app.activityViewModels
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.databinding.FragmentConnectFailBinding
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo
import com.vpn.unlimitedvpn.proxy.firebase.event.EventName
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.ServerLocationUiState
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.ServerLocationViewModel
import com.vpn.unlimitedvpn.proxy.widget.logEvent
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.toast
import dagger.hilt.android.AndroidEntryPoint
import de.blinkt.openvpn.OpenVpnApi
import kotlin.getValue

@AndroidEntryPoint
class ConnectFailFragment: BaseFragment<FragmentConnectFailBinding>(FragmentConnectFailBinding::inflate) {
    private val serverLocationViewModel: ServerLocationViewModel by activityViewModels()

    override fun initData() {

    }

    override fun setupView() {
        logEvent(EventName.connect_fail_view)
        // Ads disabled
        // loadNativeAll()

        binding.apply {
            ivBack.tap {
                popBackStack()
            }

            tvChangeLocation.tap {
                logEvent(EventName.change_location_click)
                loadAndShowInterAll {
                    safeNavigate(ConnectFailFragmentDirections.actionConnectFailFragmentToServerLocationFragment())
                }
            }

            tvReconnect.tap {
                logEvent(EventName.reconnect_click)
                when (val uiState = serverLocationViewModel.uiState.value) {
                    is ServerLocationUiState.Success -> {
                        uiState.selectedServerInfo?.let {
                            startVpnService(it)
                            // Ads disabled - directly execute callback
                            // loadAndShowInterAll {
                                popBackStack()
                            // }
                        } ?: toast(getString(R.string.cannot_get_server))
                    }

                    else -> toast(getString(R.string.cannot_get_server))
                }
            }
        }
    }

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

    override fun dataCollect() {

    }
}