package edu.bluejack24_2.actionknight.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.bluejack24_2.actionknight.data.repository.ActivityRepositoryImpl
import edu.bluejack24_2.actionknight.data.repository.ChatRepositoryImpl
import edu.bluejack24_2.actionknight.data.repository.NotificationRepositoryImpl
import edu.bluejack24_2.actionknight.data.repository.ShopRepositoryImpl
import edu.bluejack24_2.actionknight.domain.repository.ActivityRepository
import edu.bluejack24_2.actionknight.data.repository.UserRepositoryImpl
import edu.bluejack24_2.actionknight.domain.repository.ChatRepository
import edu.bluejack24_2.actionknight.domain.repository.NotificationRepository
import edu.bluejack24_2.actionknight.domain.repository.ShopRepository
import edu.bluejack24_2.actionknight.domain.repository.UserRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindActivityRepository(
        activtiyRepositoryImpl: ActivityRepositoryImpl
    ): ActivityRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        chatRepositoryImpl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindShopRepository(
        shopRepository: ShopRepositoryImpl
    ): ShopRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository
}