package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface YemeniIdAuditLogDao {
    @Query("SELECT * FROM yemeni_id_audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<YemeniIdAuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: YemeniIdAuditLog): Long

    @Query("DELETE FROM yemeni_id_audit_logs")
    suspend fun clearAllAuditLogs()
}
