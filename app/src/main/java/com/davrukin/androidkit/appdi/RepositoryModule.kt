package com.davrukin.androidkit.appdi

import com.davrukin.androidkit.data.repository.GreetingRepositoryImpl
import com.davrukin.androidkit.domain.repository.GreetingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    internal abstract fun bindGreetingRepository(impl: GreetingRepositoryImpl): GreetingRepository
}
