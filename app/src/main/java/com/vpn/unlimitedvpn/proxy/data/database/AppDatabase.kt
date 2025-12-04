package com.vpn.unlimitedvpn.proxy.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.vpn.unlimitedvpn.proxy.data.database.dao.AppDao
import com.vpn.unlimitedvpn.proxy.data.database.entities.AppModel

@Database(entities = [AppModel::class],version = 1)
abstract class AppDatabase: RoomDatabase() {
    abstract fun filesDao(): AppDao
}