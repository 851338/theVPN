package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hoc081098.flowext.combine
import com.stylify.rbx.clothes.skincreator.widget.WHILE_UI_SUBSCRIBED
import com.vpn.unlimitedvpn.proxy.domain.model.GroupVpnGateServer
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import com.vpn.unlimitedvpn.proxy.domain.repository.ServerLocationRepository
import com.vpn.unlimitedvpn.proxy.firebase.ads.RewardManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServerLocationViewModel @Inject constructor(
    private val serverLocationRepository: ServerLocationRepository,
    private val rewardManager: RewardManager
) : ViewModel() {
    private val _searchQuery = MutableStateFlow<String>("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _serverGroups = MutableStateFlow<List<GroupVpnGateServer>>(emptyList())
    private val _error = MutableStateFlow<Throwable?>(null)

    @OptIn(FlowPreview::class)
    val uiState: StateFlow<ServerLocationUiState> =
        combine(
            _serverGroups,
            serverLocationRepository.getSelectedServerInfo(),
            rewardManager.listIpViewedReward,
            rewardManager.isViewedRewardAll,
            searchQuery.debounce(300),
            isRefreshing,
            _error
        ) { groups, selectedServer,listIpViewedReward, isViewedRewardAll, query, refreshing, error ->

            if (error != null) {
                return@combine ServerLocationUiState.Error(
                    throwable = error
                )
            }

            if (refreshing) {
                return@combine ServerLocationUiState.Loading
            }

            if (groups.isEmpty()) {
                return@combine ServerLocationUiState.Loading
            }

            val filteredGroups = if (query.isBlank()) {
                groups
            } else {
                groups.filter { group ->
                    group.hostName.contains(query, ignoreCase = true)
                }
            }.map { filteredGroup ->
                filteredGroup.copy(listVpnGateServer = filteredGroup.listVpnGateServer.map {
                    it.copy(isViewedReward = rewardManager.isIpViewedRewardServer(it.ip) || isViewedRewardAll)
                })
            }

            ServerLocationUiState.Success(
                listServerGroup = filteredGroups,
                selectedServerInfo = selectedServer
            )
        }
            .onStart { emit(ServerLocationUiState.Loading) }
            .stateIn(
                scope = viewModelScope,
                started = WHILE_UI_SUBSCRIBED,
                initialValue = ServerLocationUiState.Loading
            )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _error.value = null

            val savedServerInfoDeferred = async {
                serverLocationRepository.getSelectedServerInfo().firstOrNull()
            }

            val allServersResult = serverLocationRepository.getAllVpnGateServer()

            val savedServerInfo = savedServerInfoDeferred.await()

            allServersResult.fold(
                onSuccess = { freshGroups ->
                    val groupsWithSelection = if (savedServerInfo == null) {
                        freshGroups
                    } else {
                        freshGroups.map { group ->
                            val groupIsSelected = group.hostName == savedServerInfo.countryLong
                            group.copy(
                                isSelected = groupIsSelected,
                                listVpnGateServer = group.listVpnGateServer.map { server ->
                                    server.copy(isSelected = server.ip == savedServerInfo.ip)
                                }
                            )
                        }
                    }
                    _serverGroups.value = groupsWithSelection
                },
                onFailure = { e ->
                    _serverGroups.value = emptyList()
                    _error.value = e
                }
            )

            _isRefreshing.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateGroupServer(groupServer: GroupVpnGateServer) {
        viewModelScope.launch {
            val groupServerUpdated = _serverGroups.value.map {
                if (groupServer.hostName == it.hostName) it.copy(isExpand = !it.isExpand) else it
            }
            _serverGroups.value = groupServerUpdated
        }
    }

    fun updateServerSelected(server: VpnGateServerDomain) {
        viewModelScope.launch {
            val groupServerUpdated = _serverGroups.value.map {
                it.copy(
                    isSelected = it.hostName == server.countryLong,
                    listVpnGateServer = it.listVpnGateServer.map {
                        it.copy(isSelected = it.ip == server.ip)
                    })
            }
            _serverGroups.value = groupServerUpdated

            serverLocationRepository.saveSelectedServer(server)
        }
    }

    fun addIpViewedReward(ip: String) {
        rewardManager.addIpViewedReward(ip)
    }

    fun setUserViewedRewardAll() {
        rewardManager.setUserViewedRewardAll()
    }
}