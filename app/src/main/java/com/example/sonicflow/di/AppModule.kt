package com.example.sonicflow.di

import android.content.Context
import androidx.room.Room
import coil.ImageLoader
import coil.fetch.MediaDataSourceFetcher
import com.example.sonicflow.data.UserPreferences
import com.example.sonicflow.data.dataSources.local.room.dao.PlaylistDao
import com.example.sonicflow.data.dataSources.local.room.dao.UserDao
import com.example.sonicflow.data.dataSources.local.room.db.SonicFlowDatabase
import com.example.sonicflow.data.repository.AuthRepositoryImpl
import com.example.sonicflow.data.repository.MusicRepositoryImpl
import com.example.sonicflow.data.repository.PlaylistRepositoryImpl
import com.example.sonicflow.data.repository.WaveformRepositoryImpl
import com.example.sonicflow.domain.repository.AuthRepository
import com.example.sonicflow.domain.repository.MusicRepository
import com.example.sonicflow.domain.repository.PlaylistRepository
import com.example.sonicflow.domain.repository.WaveformRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindMusicRepository(impl: MusicRepositoryImpl): MusicRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        playlistRepositoryImpl: PlaylistRepositoryImpl
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindWaveformRepository(
        waveformRepositoryImpl: WaveformRepositoryImpl
    ): WaveformRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SonicFlowDatabase {
        return Room.databaseBuilder(
            context,
            SonicFlowDatabase::class.java,
            "sonicflow_db"
        ).build()
    }

    @Provides
    fun provideUserDao(db: SonicFlowDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideImageLoader(
        @ApplicationContext context: Context
    ): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(coil.decode.VideoFrameDecoder.Factory())
            }
            .crossfade(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context

    ): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    fun providePlaylistDao(db: SonicFlowDatabase): PlaylistDao {
        return db.playlistDao()
    }

    @Provides
    fun provideWaveformDao(db: SonicFlowDatabase): com.example.sonicflow.data.dataSources.local.room.dao.WaveformDao {
        return db.waveformDao()
    }

}

