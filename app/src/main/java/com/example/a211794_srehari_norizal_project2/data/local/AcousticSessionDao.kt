package com.example.a211794_srehari_norizal_project2.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AcousticSessionDao {

    @Query("SELECT * FROM acoustic_sessions ORDER BY createdAtMillis DESC")
    fun getAllSessions(): Flow<List<AcousticSessionEntity>>

    @Query("SELECT * FROM acoustic_sessions WHERE id = :sessionId LIMIT 1")
    fun getSessionById(sessionId: Int): Flow<AcousticSessionEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AcousticSessionEntity): Long

    @Update
    suspend fun updateSession(session: AcousticSessionEntity)

    @Delete
    suspend fun deleteSession(session: AcousticSessionEntity)

    @Query("DELETE FROM acoustic_sessions")
    suspend fun clearAllSessions()
}
