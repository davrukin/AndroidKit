package com.davrukin.androidkit.appdi

import com.davrukin.androidkit.analytics.AndroidKitAnalytics
import com.davrukin.androidkit.analytics.domain.AnalyticsTracker
import com.davrukin.androidkit.analytics.domain.Logger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {

    @Provides
    @Singleton
    fun provideLogger(): Logger {
        return AndroidKitAnalytics.logcatLogger()
    }

    @Provides
    @Singleton
    fun provideAnalyticsTracker(): AnalyticsTracker {
        return AndroidKitAnalytics.noOpTracker()
    }
}
