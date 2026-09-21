package com.example.data

import kotlinx.coroutines.flow.Flow

class CharacterRepository(private val characterDao: CharacterDao) {
    val allProfiles: Flow<List<CharacterProfile>> = characterDao.getAllProfiles()

    suspend fun insert(profile: CharacterProfile) = characterDao.insertProfile(profile)

    suspend fun delete(profile: CharacterProfile) = characterDao.deleteProfile(profile)

    suspend fun getProfileById(id: Int) = characterDao.getProfileById(id)
}
