package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SecondaryDocumentDao {
    @Query("SELECT * FROM secondary_documents WHERE parentNationalNumber = :parentNationalNumber ORDER BY timestamp DESC")
    fun getDocumentsForCard(parentNationalNumber: String): Flow<List<SecondaryDocument>>

    @Query("SELECT * FROM secondary_documents WHERE id = :id LIMIT 1")
    suspend fun getDocumentById(id: Long): SecondaryDocument?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocument(document: SecondaryDocument): Long

    @Delete
    suspend fun deleteDocument(document: SecondaryDocument)
}
