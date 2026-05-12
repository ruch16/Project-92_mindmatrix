package com.kaushalya.karnataka.data.db.dao

import androidx.room.*
import com.kaushalya.karnataka.data.db.entity.AppUser
import com.kaushalya.karnataka.data.db.entity.UserRole

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: AppUser)

    @Query("SELECT * FROM app_users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): AppUser?

    @Query("SELECT * FROM app_users WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): AppUser?

    @Query("SELECT * FROM app_users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): AppUser?

    @Query("SELECT * FROM app_users WHERE email = :email AND passwordHash = :hash AND role = :role LIMIT 1")
    suspend fun login(email: String, hash: String, role: UserRole): AppUser?

    @Query("UPDATE app_users SET workerId = :workerId WHERE id = :userId")
    suspend fun linkWorkerProfile(userId: String, workerId: String)

    @Query("SELECT COUNT(*) FROM app_users WHERE email = :email")
    suspend fun emailExists(email: String): Int

    @Query("SELECT COUNT(*) FROM app_users WHERE phone = :phone")
    suspend fun phoneExists(phone: String): Int
}
