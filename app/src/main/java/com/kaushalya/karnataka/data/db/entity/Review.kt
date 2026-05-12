package com.kaushalya.karnataka.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "reviews",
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
data class Review(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val workerId: String,
    val reviewerName: String,
    val reviewerPhone: String = "",
    val rating: Float,
    val comment: String = "",
    val commentKannada: String = "",
    val serviceCardId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
