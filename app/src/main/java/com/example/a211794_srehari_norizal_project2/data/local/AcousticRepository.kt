package com.example.a211794_srehari_norizal_project2.data.local

import kotlinx.coroutines.flow.Flow

class AcousticRepository(private val dao: AcousticSessionDao) {

    val allSessions: Flow<List<AcousticSessionEntity>> = dao.getAllSessions()

    fun getSessionById(sessionId: Int): Flow<AcousticSessionEntity?> =
        dao.getSessionById(sessionId)

    suspend fun insert(session: AcousticSessionEntity): Long =
        dao.insertSession(session)

    suspend fun update(session: AcousticSessionEntity) =
        dao.updateSession(session)

    suspend fun delete(session: AcousticSessionEntity) =
        dao.deleteSession(session)

    suspend fun clearAll() =
        dao.clearAllSessions()
}
