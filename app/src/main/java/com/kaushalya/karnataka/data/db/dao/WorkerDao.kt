package com.kaushalya.karnataka.data.db.dao

import androidx.room.*
import com.kaushalya.karnataka.data.db.entity.Worker
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkerDao {

    @Query("SELECT * FROM workers ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Worker>>

    @Query("SELECT * FROM workers WHERE id = :id")
    fun observeById(id: String): Flow<Worker?>

    @Query("SELECT * FROM workers")
    suspend fun getAll(): List<Worker>

    @Query("""
        SELECT * FROM workers
        WHERE name LIKE '%' || :query || '%'
           OR nameKannada LIKE '%' || :query || '%'
           OR trade LIKE '%' || :query || '%'
           OR tradeKannada LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun search(query: String): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(worker: Worker)

    @Update
    suspend fun update(worker: Worker)

    @Delete
    suspend fun delete(worker: Worker)

    @Query("DELETE FROM workers WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE workers SET qrCodePath = :path, updatedAt = :ts WHERE id = :id")
    suspend fun updateQrPath(id: String, path: String, ts: Long = System.currentTimeMillis())

    @Query("UPDATE workers SET averageRating = :avg, totalReviews = :count, updatedAt = :ts WHERE id = :id")
    suspend fun updateRating(id: String, avg: Float, count: Int, ts: Long = System.currentTimeMillis())

    @Query("UPDATE workers SET photoUris = :urisJson, updatedAt = :ts WHERE id = :id")
    suspend fun updatePhotoUris(id: String, urisJson: String, ts: Long = System.currentTimeMillis())
}
