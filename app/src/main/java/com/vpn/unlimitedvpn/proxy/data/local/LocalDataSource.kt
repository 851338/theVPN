package com.vpn.unlimitedvpn.proxy.data.local

import com.vpn.unlimitedvpn.proxy.data.database.dao.AppDao
import dagger.Lazy
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataSource @Inject constructor(private val appDao: Lazy<AppDao>) {

}