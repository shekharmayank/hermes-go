package com.mnksh.hermesgo.di

import com.mnksh.hermesgo.data.repository.ChatRepositoryImpl
import com.mnksh.hermesgo.data.repository.ConnectionRepositoryImpl
import com.mnksh.hermesgo.data.repository.MemoryRepositoryImpl
import com.mnksh.hermesgo.data.repository.SessionRepositoryImpl
import com.mnksh.hermesgo.domain.repository.ChatRepository
import com.mnksh.hermesgo.domain.repository.ConnectionRepository
import com.mnksh.hermesgo.domain.repository.MemoryRepository
import com.mnksh.hermesgo.domain.repository.SessionRepository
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
    abstract fun bindConnectionRepository(
        impl: ConnectionRepositoryImpl
    ): ConnectionRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(
        impl: MemoryRepositoryImpl
    ): MemoryRepository
}
