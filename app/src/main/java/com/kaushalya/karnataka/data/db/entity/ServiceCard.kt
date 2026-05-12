package com.kaushalya.karnataka.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "service_cards",
    foreignKeys = [
        ForeignKey(
            entity = Worker::class,
            parentColumns = ["id"],
            childColumns = ["workerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workerId")]
)
data class ServiceCard(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val workerId: String,
    val title: String,
    val titleKannada: String = "",
    val description: String = "",
    val descriptionKannada: String = "",
    val priceMin: Double = 0.0,
    val priceMax: Double = 0.0,
    val priceUnit: PriceUnit = PriceUnit.PER_JOB,
    val currency: String = "INR",
    val sampleImageUri: String? = null,
    val experienceYears: Int = 0,
    val availabilityDays: List<String> = emptyList(),  // ["Mon","Tue",...]
    val availableFrom: String = "09:00",
    val availableTo: String = "18:00",
    val serviceLocation: String = "",
    val tags: List<String> = emptyList(),
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
