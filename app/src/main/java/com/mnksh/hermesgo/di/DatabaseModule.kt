package com.mnksh.hermesgo.di

import android.content.Context
import androidx.room.Room
import com.mnksh.hermesgo.data.local.HermesDatabase
import com.mnksh.hermesgo.data.local.dao.ConnectionDao
import com.mnksh.hermesgo.data.local.dao.MessageDao
import com.mnksh.hermesgo.data.local.dao.SessionDao
import com.mnksh.hermesgo.data.local.dao.TrajectoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HermesDatabase {
        return Room.databaseBuilder(
            context,
            HermesDatabase::class.java,
            "hermesgo.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    fun provideSessionDao(db: HermesDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideMessageDao(db: HermesDatabase): MessageDao = db.messageDao()

    @Provides
    fun provideTrajectoryDao(db: HermesDatabase): TrajectoryDao = db.trajectoryDao()

    @Provides
    fun provideConnectionDao(db: HermesDatabase): ConnectionDao = db.connectionDao()
}
