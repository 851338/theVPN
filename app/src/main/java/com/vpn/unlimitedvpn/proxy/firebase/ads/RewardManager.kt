package com.vpn.unlimitedvpn.proxy.firebase.ads

import com.vpn.unlimitedvpn.proxy.utils.SharePrefUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RewardManager @Inject constructor(
    private val sharePrefUtils: SharePrefUtils
) {
    private val _listIpViewedReward: MutableStateFlow<List<String>> = MutableStateFlow<List<String>>(emptyList())
    val listIpViewedReward: Flow<List<String>> = _listIpViewedReward

    private val _isViewedRewardAll: MutableStateFlow<Boolean> = MutableStateFlow<Boolean>(false)
    val isViewedRewardAll = _isViewedRewardAll.asStateFlow()

    fun setUserViewedRewardAll() {
        _isViewedRewardAll.value = true
    }

    fun addIpViewedReward(ip: String) {
        _listIpViewedReward.value = _listIpViewedReward.value + ip
    }

    fun isIpViewedRewardServer(ip: String?): Boolean {
        if (!sharePrefUtils.isUseRewardServer())
            return true
        if (ip == null)
            return false
        return _listIpViewedReward.value.contains(ip)
    }
}