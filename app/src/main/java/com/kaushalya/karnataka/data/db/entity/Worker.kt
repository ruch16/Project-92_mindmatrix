package com.kaushalya.karnataka.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val nameKannada: String = "",
    val phone: String,
    val trade: String,
    val tradeKannada: String = "",
    val tradeCategory: TradeCategory = TradeCategory.OTHER,
    val district: String = "",
    val taluk: String = "",
    val village: String = "",
    val bio: String = "",
    val bioKannada: String = "",
    val profileImageUri: String? = null,
    val photoUris: List<String> = emptyList(),
    val qrCodePath: String? = null,
    val averageRating: Float = 0f,
    val totalReviews: Int = 0,
    val isVerified: Boolean = false,
    val skills: List<String> = emptyList(),
    val completedJobs: Int = 0,
    val yearsExperience: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
