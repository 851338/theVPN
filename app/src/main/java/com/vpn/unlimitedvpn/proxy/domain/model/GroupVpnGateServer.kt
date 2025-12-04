package com.vpn.unlimitedvpn.proxy.domain.model

data class GroupVpnGateServer(
    val hostName: String,
    val flagUrl: String,
    val listVpnGateServer: List<VpnGateServerDomain>,
    val isExpand: Boolean = false,
    val isSelected: Boolean = false
)