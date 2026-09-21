package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "character_profiles")
@Serializable
data class CharacterProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val scaleColor: String,
    val hornType: String,
    val physicalTraits: String,
    val clothingStyle: String,
    val personality: String,
    val timestamp: Long = System.currentTimeMillis()
)
