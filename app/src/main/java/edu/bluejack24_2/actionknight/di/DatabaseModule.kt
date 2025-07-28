package edu.bluejack24_2.actionknight.di

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.bluejack24_2.actionknight.domain.contract.NotificationService

@EntryPoint
@InstallIn(SingletonComponent::class)
interface DatabaseModule {
    
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface DatabaseModuleEntryPoint {
        fun notificationService(): NotificationService
    }
}
