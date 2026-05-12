package com.kaushalya.karnataka.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class UserRole { WORKER, CUSTOMER }

@Entity(tableName = "app_users")
data class AppUser(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String,
    val phone: String,
    val passwordHash: String,   // SHA-256 hashed — never plain text
    val role: UserRole,
    val workerId: String? = null, // linked Worker profile (role=WORKER only)
    val createdAt: Long = System.currentTimeMillis()
)
