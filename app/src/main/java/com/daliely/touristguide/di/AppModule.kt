package com.daliely.touristguide.di

import android.content.Context
import androidx.room.Room
import com.daliely.touristguide.data.local.dao.CacheDao
import com.daliely.touristguide.data.local.dao.FavoritesDao
import com.daliely.touristguide.data.local.dao.RecentPlacesDao
import com.daliely.touristguide.data.local.dao.TripsDao
import com.daliely.touristguide.data.local.db.DalielyDatabase
import com.daliely.touristguide.data.repository.GeoapifyRepositoryImpl
import com.daliely.touristguide.data.repository.PlacesLocalRepositoryImpl
import com.daliely.touristguide.data.repository.SettingsRepositoryImpl
import com.daliely.touristguide.data.repository.TripsRepositoryImpl
import com.daliely.touristguide.domain.repository.GeoapifyRepository
import com.daliely.touristguide.domain.repository.PlacesLocalRepository
import com.daliely.touristguide.domain.repository.SettingsRepository
import com.daliely.touristguide.domain.repository.TripsRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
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
    @Binds @Singleton abstract fun bindGeoapifyRepository(impl: GeoapifyRepositoryImpl): GeoapifyRepository
    @Binds @Singleton abstract fun bindPlacesLocalRepository(impl: PlacesLocalRepositoryImpl): PlacesLocalRepository
    @Binds @Singleton abstract fun bindTripsRepository(impl: TripsRepositoryImpl): TripsRepository
    @Binds @Singleton abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): DalielyDatabase =
        Room.databaseBuilder(context, DalielyDatabase::class.java, "daliely.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideFavoritesDao(db: DalielyDatabase): FavoritesDao = db.favoritesDao()
    @Provides fun provideRecentPlacesDao(db: DalielyDatabase): RecentPlacesDao = db.recentPlacesDao()
    @Provides fun provideCacheDao(db: DalielyDatabase): CacheDao = db.cacheDao()
    @Provides fun provideTripsDao(db: DalielyDatabase): TripsDao = db.tripsDao()
}

@Module
@InstallIn(SingletonComponent::class)
object LocationModule {
    @Provides
    @Singleton
    fun provideFusedLocationClient(@ApplicationContext context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
}
