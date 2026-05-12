package com.kaushalya.karnataka.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kaushalya.karnataka.data.db.dao.ReviewDao
import com.kaushalya.karnataka.data.db.dao.ServiceCardDao
import com.kaushalya.karnataka.data.db.dao.UserDao
import com.kaushalya.karnataka.data.db.dao.WorkerDao
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.AppUser
import com.kaushalya.karnataka.data.db.entity.Worker

@Database(
    entities = [Worker::class, ServiceCard::class, Review::class, AppUser::class],
    version = 3,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workerDao(): WorkerDao
    abstract fun serviceCardDao(): ServiceCardDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        const val DATABASE_NAME = "kaushalya_karnataka.db"
    }
}
