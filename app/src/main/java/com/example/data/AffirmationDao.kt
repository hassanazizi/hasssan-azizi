package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AffirmationDao {
    @Query("SELECT * FROM affirmations ORDER BY createdAt DESC")
    fun getAllAffirmations(): Flow<List<Affirmation>>

    @Query("SELECT * FROM affirmations WHERE isEnabled = 1")
    fun getEnabledAffirmations(): Flow<List<Affirmation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAffirmation(affirmation: Affirmation): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAffirmations(affirmations: List<Affirmation>)

    @Update
    suspend fun updateAffirmation(affirmation: Affirmation)

    @Delete
    suspend fun deleteAffirmation(affirmation: Affirmation)

    @Query("SELECT COUNT(*) FROM affirmations")
    suspend fun getAffirmationCount(): Int
}
