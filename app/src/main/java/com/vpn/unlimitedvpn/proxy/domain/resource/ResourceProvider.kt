package com.vpn.unlimitedvpn.proxy.domain.resource

import androidx.annotation.StringRes

interface ResourceProvider {
    fun getString(@StringRes resId: Int): String
}