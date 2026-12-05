package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "board_papers")
data class BoardPaperEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val board: String,
    val classLevel: String,
    val subject: String,
    val year: Int,
    val paperType: String,
    val medium: String,
    val fileSizeKb: Int = 640,
    val viewCount: Int = 120,
    val isVisible: Boolean = true,
    val localPdfPath: String? = null,
    val uploadedFileName: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val board: String,
    val classLevel: String,
    val isBlocked: Boolean = false,
    val readsCount: Int = 0,
    val joinedLabel: String = "04 Dec 2026"
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val boardTag: String = "All Boards",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

@Entity(tableName = "crop_diagnoses")
data class CropDiagnosisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cropName: String,
    val issueTitle: String,
    val severity: String,
    val summary: String,
    val organicFix: String,
    val chemicalFix: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val planId: String,
    val amountRupees: Int,
    val utrNumber: String,
    val screenshotUri: String?,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)
