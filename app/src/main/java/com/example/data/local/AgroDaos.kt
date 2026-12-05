package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BoardPaperDao {
    @Query("SELECT * FROM board_papers ORDER BY year DESC, createdAt DESC")
    fun getAllPapers(): Flow<List<BoardPaperEntity>>

    @Query("SELECT * FROM board_papers WHERE isVisible = 1 ORDER BY year DESC, createdAt DESC")
    fun getVisiblePapers(): Flow<List<BoardPaperEntity>>

    @Query("SELECT * FROM board_papers WHERE id = :id LIMIT 1")
    suspend fun getPaperById(id: Long): BoardPaperEntity?

    @Query("SELECT COUNT(*) FROM board_papers")
    suspend fun getPaperCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaper(paper: BoardPaperEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(papers: List<BoardPaperEntity>)

    @Update
    suspend fun updatePaper(paper: BoardPaperEntity)

    @Query("DELETE FROM board_papers WHERE id = :id")
    suspend fun deletePaperById(id: Long)

    @Query("UPDATE board_papers SET isVisible = :visible WHERE id = :id")
    suspend fun setVisibility(id: Long, visible: Boolean)

    @Query("UPDATE board_papers SET viewCount = viewCount + 1 WHERE id = :id")
    suspend fun incrementViewCount(id: Long)
}

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY id DESC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<StudentEntity>)

    @Query("UPDATE students SET isBlocked = :blocked WHERE id = :id")
    suspend fun setBlocked(id: Long, blocked: Boolean)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()
}

@Dao
interface CropDiagnosisDao {
    @Query("SELECT * FROM crop_diagnoses ORDER BY timestamp DESC")
    fun getRecentDiagnoses(): Flow<List<CropDiagnosisEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiagnosis(diagnosis: CropDiagnosisEntity): Long
}

@Dao
interface PaymentRequestDao {
    @Query("SELECT * FROM payment_requests ORDER BY createdAt DESC")
    fun getAllRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests ORDER BY createdAt DESC LIMIT 1")
    fun getLatestRequest(): Flow<PaymentRequestEntity?>

    @Query("SELECT COUNT(*) FROM payment_requests")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: PaymentRequestEntity): Long

    @Query("UPDATE payment_requests SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)
}
