package com.vpn.unlimitedvpn.proxy.data.repositories

import com.vpn.unlimitedvpn.proxy.data.local.UserPreferencesLocalDataSource
import com.vpn.unlimitedvpn.proxy.data.remote.ServerLocationRemoteDataSource
import com.vpn.unlimitedvpn.proxy.di.IoDispatcher
import com.vpn.unlimitedvpn.proxy.domain.model.GroupVpnGateServer
import com.vpn.unlimitedvpn.proxy.domain.model.SelectedServerInfo
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import com.vpn.unlimitedvpn.proxy.domain.repository.ServerLocationRepository
import com.vpn.unlimitedvpn.proxy.widget.runSuspendCatching
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServerLocationRepositoryImpl @Inject constructor(
    private val userPreferencesLocalDataSource: UserPreferencesLocalDataSource,
    private val serverLocationRemoteDataSource: ServerLocationRemoteDataSource,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
): ServerLocationRepository {
    override suspend fun getAllVpnGateServer(): Result<List<GroupVpnGateServer>> =
        runSuspendCatching(ioDispatcher) {
            val listVpnGateServer = serverLocationRemoteDataSource
                .getAllData()
                .map { it.toDomain() }
                .filter { it.ip.isNotBlank() && it.countryLong != "Reversed" }

            val groupedByCountry: Map<String, List<VpnGateServerDomain>> =
                listVpnGateServer
                    .filter { it.countryShort.isNotBlank() || it.countryLong.isNotBlank() }
                    .groupBy { domain ->
                        if (domain.countryLong.isNotBlank()) {
                            domain.countryLong
                        } else {
                            domain.countryShort.uppercase()
                        }
                    }

            val result: List<GroupVpnGateServer> = groupedByCountry
                .map { (countryShort, servers) ->
                    val first = servers.first()

                    val hostName = if (first.countryLong.isNotBlank()) {
                        first.countryLong
                    } else {
                        countryShort
                    }

                    val flagUrl = if (first.flagUrl.isNotBlank()) {
                        first.flagUrl
                    } else {
                        "https://www.vpngate.net/images/flags/${countryShort.uppercase()}.png"
                    }

                    GroupVpnGateServer(
                        hostName = hostName,
                        flagUrl = flagUrl,
                        listVpnGateServer = servers
                            .take(10)
                            .filter { it.openVpnConfigBase64.isNotBlank() }
                            .sortedBy { it.ping },
                        isSelected = false
                    )
                }
                .sortedBy { it.hostName }

            result
        }

    override fun getSelectedServerInfo(): Flow<SelectedServerInfo?> = userPreferencesLocalDataSource.getSelectedServerInfo()

    override suspend fun saveSelectedServer(server: VpnGateServerDomain) = userPreferencesLocalDataSource.saveSelectedServerInfo(server.toSelectedServerInfo())
}