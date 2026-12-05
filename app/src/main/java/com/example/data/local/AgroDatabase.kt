package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AgroConstants

@Database(
    entities = [
        BoardPaperEntity::class,
        StudentEntity::class,
        NotificationEntity::class,
        CropDiagnosisEntity::class,
        PaymentRequestEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AgroDatabase : RoomDatabase() {
    abstract fun boardPaperDao(): BoardPaperDao
    abstract fun studentDao(): StudentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun cropDiagnosisDao(): CropDiagnosisDao
    abstract fun paymentRequestDao(): PaymentRequestDao

    companion object {
        @Volatile
        private var INSTANCE: AgroDatabase? = null

        fun getInstance(context: Context): AgroDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AgroDatabase::class.java,
                    "agro_student_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

suspend fun ensureDatabaseSeeded(db: AgroDatabase) {
    if (db.boardPaperDao().getPaperCount() == 0) {
        db.boardPaperDao().insertAll(buildInitialBoardPapers())
    }
    if (db.studentDao().getStudentCount() == 0) {
        db.studentDao().insertAll(buildInitialStudents())
    }
    if (db.notificationDao().getCount() == 0) {
        db.notificationDao().insertAll(buildInitialNotifications())
    }
    if (db.paymentRequestDao().getCount() == 0) {
        db.paymentRequestDao().insertRequest(
            PaymentRequestEntity(
                studentName = "Aman Verma",
                planId = "MONTHLY_49",
                amountRupees = 49,
                utrNumber = "433918274612",
                screenshotUri = null,
                status = "PENDING"
            )
        )
    }
}

private fun buildInitialBoardPapers(): List<BoardPaperEntity> {
    val list = mutableListOf<BoardPaperEntity>()
    val years = listOf(2024, 2023, 2022, 2021, 2020, 2019)
    val classes = listOf("10th", "11th", "12th")

    AgroConstants.ALL_BOARDS.forEachIndexed { boardIdx, board ->
        val shortBoard = board.substringBefore(" (")
        classes.forEachIndexed { classIdx, cls ->
            val subject = if (cls == "10th") "Agriculture / Krishi Vigyan" else "Agriculture"
            years.forEachIndexed { yrIdx, year ->
                list += BoardPaperEntity(
                    title = "$shortBoard $cls $subject $year Original Paper",
                    board = board,
                    classLevel = cls,
                    subject = subject,
                    year = year,
                    paperType = "Original Paper",
                    medium = if ((boardIdx + yrIdx) % 3 == 2) "English" else "Hindi",
                    fileSizeKb = 520 + (yrIdx * 35),
                    viewCount = 1420 - (boardIdx * 65) - (yrIdx * 40),
                    isVisible = true
                )
                if (year >= 2022) {
                    list += BoardPaperEntity(
                        title = "$shortBoard $cls $subject $year Solved Paper",
                        board = board,
                        classLevel = cls,
                        subject = subject,
                        year = year,
                        paperType = "Solved Paper",
                        medium = "Hindi",
                        fileSizeKb = 780 + (classIdx * 45),
                        viewCount = 980 - (boardIdx * 40),
                        isVisible = true
                    )
                }
                if (year == 2024 || year == 2023) {
                    list += BoardPaperEntity(
                        title = "$shortBoard $cls $year ${if (yrIdx % 2 == 0) "Topper Copy" else "Answer Key"}",
                        board = board,
                        classLevel = cls,
                        subject = subject,
                        year = year,
                        paperType = if (yrIdx % 2 == 0) "Topper Copy" else "Answer Key",
                        medium = if (boardIdx % 2 == 0) "Hindi" else "English",
                        fileSizeKb = 910,
                        viewCount = 1650 - (boardIdx * 80),
                        isVisible = true
                    )
                }
            }

            if (boardIdx in listOf(0, 1, 2, 9)) {
                list += BoardPaperEntity(
                    title = "$shortBoard $cls Agriculture 2024 English Medium",
                    board = board,
                    classLevel = cls,
                    subject = subject,
                    year = 2024,
                    paperType = "Solved Paper",
                    medium = "English",
                    fileSizeKb = 690,
                    viewCount = 870,
                    isVisible = true
                )
                list += BoardPaperEntity(
                    title = "$shortBoard $cls 2025 Guess Paper (90% Expected)",
                    board = board,
                    classLevel = cls,
                    subject = subject,
                    year = 2025,
                    paperType = "Guess Paper",
                    medium = "Hindi",
                    fileSizeKb = 840,
                    viewCount = 2140,
                    isVisible = true
                )
            }
        }
    }
    return list
}

private fun buildInitialStudents(): List<StudentEntity> = listOf(
    StudentEntity(name = "Aman Verma", phone = "+91 98391 22410", board = "UP Board (Prayagraj)", classLevel = "12th", isBlocked = false, readsCount = 14, joinedLabel = "04 Dec 2026"),
    StudentEntity(name = "Priya Kumari", phone = "+91 91234 78512", board = "Bihar Board (BSEB)", classLevel = "12th", isBlocked = false, readsCount = 11, joinedLabel = "04 Dec 2026"),
    StudentEntity(name = "Rohit Choudhary", phone = "+91 97821 55309", board = "Rajasthan Board (RBSE)", classLevel = "11th", isBlocked = false, readsCount = 8, joinedLabel = "03 Dec 2026"),
    StudentEntity(name = "Deepak Patidar", phone = "+91 94250 11984", board = "MP Board (MPBSE)", classLevel = "12th", isBlocked = false, readsCount = 19, joinedLabel = "03 Dec 2026"),
    StudentEntity(name = "Harpreet Singh", phone = "+91 98140 66231", board = "Punjab Board (PSEB)", classLevel = "10th", isBlocked = false, readsCount = 6, joinedLabel = "02 Dec 2026"),
    StudentEntity(name = "Ankit Yadav", phone = "+91 99911 40872", board = "Haryana Board (HBSE)", classLevel = "12th", isBlocked = true, readsCount = 3, joinedLabel = "01 Dec 2026"),
    StudentEntity(name = "Sneha Rawat", phone = "+91 96342 88105", board = "Uttarakhand Board (UBSE)", classLevel = "11th", isBlocked = false, readsCount = 9, joinedLabel = "01 Dec 2026"),
    StudentEntity(name = "Vikash Sahu", phone = "+91 97554 32910", board = "Chhattisgarh Board (CGBSE)", classLevel = "10th", isBlocked = false, readsCount = 7, joinedLabel = "30 Nov 2026")
)

private fun buildInitialNotifications(): List<NotificationEntity> = listOf(
    NotificationEntity(
        title = "UP Board 12th ka 2024 Paper Aa Gaya!",
        message = "Prayagraj Board 2024 Original + Topper Copy ab Agro Sathi Plan se padhne ke liye ready hai.",
        boardTag = "UP Board (Prayagraj)",
        isRead = false
    ),
    NotificationEntity(
        title = "Agro Sathi Time Plans Live: Rs. 19 & Rs. 49",
        message = "1 Din ka Plan (Rs. 19) ya 1 Mahine ka Plan (Rs. 49) lein aur sabhi Board Papers unlock karein.",
        boardTag = "All Boards",
        isRead = false
    )
)
