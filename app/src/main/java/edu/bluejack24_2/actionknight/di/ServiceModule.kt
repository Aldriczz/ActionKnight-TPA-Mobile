package edu.bluejack24_2.actionknight.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import edu.bluejack24_2.actionknight.domain.contract.ActivityService
import edu.bluejack24_2.actionknight.domain.contract.ChatService
import edu.bluejack24_2.actionknight.domain.contract.CloudinaryService
import edu.bluejack24_2.actionknight.domain.contract.NotificationService
import edu.bluejack24_2.actionknight.domain.contract.ShopService
import edu.bluejack24_2.actionknight.domain.contract.UserService
import edu.bluejack24_2.actionknight.domain.service.ActivityServiceImpl
import edu.bluejack24_2.actionknight.domain.service.ChatServiceImpl
import edu.bluejack24_2.actionknight.domain.service.CloudinaryServiceImpl
import edu.bluejack24_2.actionknight.domain.service.NotificationServiceImpl
import edu.bluejack24_2.actionknight.domain.service.ShopServiceImpl
import edu.bluejack24_2.actionknight.domain.service.UserServiceImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceModule {
    @Binds
    @Singleton
    abstract fun bindCloudinaryService(
        cloudinaryServiceImpl: CloudinaryServiceImpl
    ): CloudinaryService

    @Binds
    @Singleton
    abstract fun bindActivityService(
        activityServiceImpl: ActivityServiceImpl
    ): ActivityService

    @Binds
    @Singleton
    abstract fun bindUserService(
        userServiceImpl: UserServiceImpl
    ): UserService

    @Binds
    @Singleton
    abstract fun bindChatService(
        chatServiceImpl: ChatServiceImpl
    ): ChatService

    @Binds
    @Singleton
    abstract fun bindShopService(
        shopServiceImpl: ShopServiceImpl
    ): ShopService

    @Binds
    @Singleton
    abstract fun bindNotificationService(
        notificationServiceImpl: NotificationServiceImpl
    ): NotificationService

}