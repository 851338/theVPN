package com.vpn.unlimitedvpn.proxy.di

import com.vpn.unlimitedvpn.proxy.domain.repository.ServerLocationRepository
import com.vpn.unlimitedvpn.proxy.data.repositories.ServerLocationRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Singleton
    @Binds
    abstract fun bindTaskRepository(repository: ServerLocationRepositoryImpl): ServerLocationRepository
}