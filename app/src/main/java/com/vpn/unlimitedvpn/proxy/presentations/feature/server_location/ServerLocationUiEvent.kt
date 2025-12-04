package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain

sealed interface ServerLocationUiEvent {
    data class SelectServerLocation(val vpnGateServerDomain: VpnGateServerDomain): ServerLocationUiEvent
}