package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface YemeniCardDao {
    @Query("SELECT * FROM yemeni_cards ORDER BY timestamp DESC")
    fun getAllCards(): Flow<List<YemeniCard>>

    @Query("SELECT * FROM yemeni_cards WHERE isFavorite = 1")
    fun getFavoriteCards(): Flow<List<YemeniCard>>

    @Query("SELECT * FROM yemeni_cards WHERE id = :id LIMIT 1")
    suspend fun getCardById(id: Int): YemeniCard?

    @Query("SELECT * FROM yemeni_cards WHERE fullName LIKE :query OR nationalNumber LIKE :query")
    fun searchCards(query: String): Flow<List<YemeniCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: YemeniCard): Long

    @Update
    suspend fun updateCard(card: YemeniCard)

    @Delete
    suspend fun deleteCard(card: YemeniCard)
}
