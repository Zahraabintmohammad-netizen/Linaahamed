package com.example.data

import kotlinx.coroutines.flow.Flow

class YemeniCardRepository(
    private val yemeniCardDao: YemeniCardDao,
    private val yemeniIdAuditLogDao: YemeniIdAuditLogDao,
    private val secondaryDocumentDao: SecondaryDocumentDao
) {
    val allCards: Flow<List<YemeniCard>> = yemeniCardDao.getAllCards()
    val favoriteCards: Flow<List<YemeniCard>> = yemeniCardDao.getFavoriteCards()
    val allAuditLogs: Flow<List<YemeniIdAuditLog>> = yemeniIdAuditLogDao.getAllAuditLogs()

    fun getDocumentsForCard(parentNationalNumber: String): Flow<List<SecondaryDocument>> {
        return secondaryDocumentDao.getDocumentsForCard(parentNationalNumber)
    }

    suspend fun insertSecondaryDocument(document: SecondaryDocument): Long {
        return secondaryDocumentDao.insertDocument(document)
    }

    suspend fun deleteSecondaryDocument(document: SecondaryDocument) {
        secondaryDocumentDao.deleteDocument(document)
    }

    fun searchCards(query: String): Flow<List<YemeniCard>> {
        return yemeniCardDao.searchCards("%$query%")
    }

    suspend fun getCardById(id: Int): YemeniCard? {
        return yemeniCardDao.getCardById(id)
    }

    suspend fun insertCard(card: YemeniCard): Long {
        return yemeniCardDao.insertCard(card)
    }

    suspend fun updateCard(card: YemeniCard) {
        yemeniCardDao.updateCard(card)
    }

    suspend fun deleteCard(card: YemeniCard) {
        yemeniCardDao.deleteCard(card)
    }

    suspend fun insertAuditLog(log: YemeniIdAuditLog): Long {
        return yemeniIdAuditLogDao.insertAuditLog(log)
    }

    suspend fun clearAllAuditLogs() {
        yemeniIdAuditLogDao.clearAllAuditLogs()
    }
}
