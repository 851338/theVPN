package com.vpn.unlimitedvpn.proxy.data.resources

import android.content.Context
import androidx.annotation.StringRes
import com.vpn.unlimitedvpn.proxy.domain.resource.ResourceProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ResourceProviderImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : ResourceProvider {
    override fun getString(@StringRes resId: Int): String = context.getString(resId)
}