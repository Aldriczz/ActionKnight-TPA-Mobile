//package edu.bluejack24_2.actionknight.di
//
//import dagger.Binds
//import dagger.Module
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import edu.bluejack24_2.actionknight.data.repository.UserRepositoryImpl
//import edu.bluejack24_2.actionknight.domain.repository.UserRepository
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//abstract class ServiceModule {
//    @Binds
//    @Singleton
//    abstract fun bindUserRepository(
//        userRepositoryImpl: UserRepositoryImpl
//    ): UserRepository
//}