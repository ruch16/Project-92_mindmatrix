package com.kaushalya.karnataka.data.db.dao

import androidx.room.*
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceCardDao {

    @Query("SELECT * FROM service_cards WHERE workerId = :workerId ORDER BY createdAt DESC")
    fun observeByWorker(workerId: String): Flow<List<ServiceCard>>

    @Query("SELECT * FROM service_cards WHERE id = :id")
    suspend fun getById(id: String): ServiceCard?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: ServiceCard)

    @Update
    suspend fun update(card: ServiceCard)

    @Delete
    suspend fun delete(card: ServiceCard)

    @Query("DELETE FROM service_cards WHERE id = :id")
    suspend fun deleteById(id: String)
}
