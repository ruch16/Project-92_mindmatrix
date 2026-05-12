package com.kaushalya.karnataka.data.db.dao

import androidx.room.*
import com.kaushalya.karnataka.data.db.entity.Review
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {

    @Query("SELECT * FROM reviews WHERE workerId = :workerId ORDER BY createdAt DESC")
    fun observeByWorker(workerId: String): Flow<List<Review>>

    @Query("SELECT AVG(rating) FROM reviews WHERE workerId = :workerId")
    suspend fun averageRating(workerId: String): Float?

    @Query("SELECT COUNT(*) FROM reviews WHERE workerId = :workerId")
    suspend fun countByWorker(workerId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(review: Review)

    @Delete
    suspend fun delete(review: Review)

    @Query("DELETE FROM reviews WHERE id = :id")
    suspend fun deleteById(id: String)
}
