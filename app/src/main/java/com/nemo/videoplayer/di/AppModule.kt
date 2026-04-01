package com.nemo.videoplayer.di

import android.content.Context
import androidx.room.Room
import com.nemo.videoplayer.data.local.db.FavoriteDao
import com.nemo.videoplayer.data.local.db.HistoryDao
import com.nemo.videoplayer.data.local.db.NemoDatabase
import com.nemo.videoplayer.data.local.db.VideoDao
import com.nemo.videoplayer.data.repository.SettingsRepositoryImpl
import com.nemo.videoplayer.data.repository.VideoRepositoryImpl
import com.nemo.videoplayer.domain.repository.SettingsRepository
import com.nemo.videoplayer.domain.repository.VideoRepository
import dagger.Binds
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
    fun provideDatabase(@ApplicationContext context: Context): NemoDatabase {
        return Room.databaseBuilder(
            context,
            NemoDatabase::class.java,
            "nemo_database"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideVideoDao(db: NemoDatabase): VideoDao = db.videoDao()

    @Provides
    fun provideHistoryDao(db: NemoDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideFavoriteDao(db: NemoDatabase): FavoriteDao = db.favoriteDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(impl: VideoRepositoryImpl): VideoRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
