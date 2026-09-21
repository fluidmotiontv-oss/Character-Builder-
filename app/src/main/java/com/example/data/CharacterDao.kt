package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM character_profiles ORDER BY timestamp DESC")
    fun getAllProfiles(): Flow<List<CharacterProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CharacterProfile)

    @Delete
    suspend fun deleteProfile(profile: CharacterProfile)

    @Query("SELECT * FROM character_profiles WHERE id = :id")
    suspend fun getProfileById(id: Int): CharacterProfile?
}
