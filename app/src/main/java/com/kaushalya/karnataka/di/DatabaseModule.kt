package com.kaushalya.karnataka.di

import android.content.Context
import androidx.room.Room
import com.kaushalya.karnataka.data.db.AppDatabase
import com.kaushalya.karnataka.data.db.dao.ReviewDao
import com.kaushalya.karnataka.data.db.dao.ServiceCardDao
import com.kaushalya.karnataka.data.db.dao.UserDao
import com.kaushalya.karnataka.data.db.dao.WorkerDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideUserDao(db: AppDatabase): UserDao = db.userDao()
    @Provides fun provideWorkerDao(db: AppDatabase): WorkerDao = db.workerDao()
    @Provides fun provideServiceCardDao(db: AppDatabase): ServiceCardDao = db.serviceCardDao()
    @Provides fun provideReviewDao(db: AppDatabase): ReviewDao = db.reviewDao()
}
