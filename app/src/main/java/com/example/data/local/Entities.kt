package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true), Index(value = ["hostelId"]), Index(value = ["role"])]
)
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: String, // SUPER_ADMIN | WARDEN | STUDENT
    val hostelId: String? = null,
    val approvalStatus: String = "PENDING", // PENDING | APPROVED | DEACTIVATED
    val emailVerified: Boolean = false,
    val rollNumber: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "hostels",
    indices = [Index(value = ["code"])]
)
data class HostelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val code: String,
    val blockType: String = "Boys", // Boys | Girls | Co-Ed
    val capacity: Int = 200,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "menus",
    indices = [Index(value = ["hostelId", "date"], unique = true)]
)
data class MenuEntity(
    @PrimaryKey val id: String, // Deterministic: "${hostelId}_${date}"
    val hostelId: String,
    val date: String, // YYYY-MM-DD
    val breakfastItems: String,
    val lunchItems: String,
    val snacksItems: String,
    val dinnerItems: String,
    val breakfastDeadlineMs: Long,
    val lunchDeadlineMs: Long,
    val snacksDeadlineMs: Long,
    val dinnerDeadlineMs: Long,
    val published: Boolean = true,
    val updatedByUid: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun deterministicId(hostelId: String, date: String): String = "${hostelId}_$date"
    }
}

@Entity(
    tableName = "selections",
    indices = [
        Index(value = ["studentUid", "date"], unique = true),
        Index(value = ["hostelId", "date"])
    ]
)
data class SelectionEntity(
    @PrimaryKey val id: String, // Deterministic: "${studentUid}_${date}"
    val studentUid: String,
    val hostelId: String,
    val date: String, // YYYY-MM-DD
    val breakfast: String = "NONE", // EAT | SKIP | NONE
    val lunch: String = "NONE",
    val snacks: String = "NONE",
    val dinner: String = "NONE",
    val submittedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun deterministicId(studentUid: String, date: String): String = "${studentUid}_$date"
    }
}

@Entity(
    tableName = "audit_logs",
    indices = [Index(value = ["timestamp"])]
)
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actorUid: String,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val details: String,
    val timestamp: Long = System.currentTimeMillis()
)
