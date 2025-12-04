package com.vpn.unlimitedvpn.proxy.presentations.feature.container

import com.vpn.unlimitedvpn.proxy.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ContainerViewModel @Inject constructor(): BaseViewModel<ContainerUiState>() {
    override fun initState(): ContainerUiState {
        return ContainerUiState(state = "")
    }

}