package com.vpn.unlimitedvpn.proxy.domain.repository

import com.vpn.unlimitedvpn.proxy.domain.model.GroupVpnGateServer
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import kotlinx.coroutines.flow.Flow

interface ServerLocationRepository {
    suspend fun getAllVpnGateServer(): Result<List<GroupVpnGateServer>>
    fun getSelectedServerInfo(): Flow<SelectedServerInfo?>
    suspend fun saveSelectedServer(serverDomain: VpnGateServerDomain)
}