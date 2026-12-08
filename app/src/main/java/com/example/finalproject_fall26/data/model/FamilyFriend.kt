package com.example.finalproject_fall26.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_friends")
data class FamilyFriend(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val caregiverUid: String,
    val name: String,
    val relationship: String,
    val picturePath: String,
    val audioGreetingPath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)