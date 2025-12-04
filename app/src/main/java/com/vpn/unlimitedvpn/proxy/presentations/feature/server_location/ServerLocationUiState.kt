package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import com.vpn.unlimitedvpn.proxy.domain.model.GroupVpnGateServer
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo

sealed interface ServerLocationUiState {
    data object Loading: ServerLocationUiState
    data class Error(val throwable: Throwable): ServerLocationUiState
    data class Success(val listServerGroup: List<GroupVpnGateServer>, val selectedServerInfo: SelectedServerInfo?): ServerLocationUiState
}