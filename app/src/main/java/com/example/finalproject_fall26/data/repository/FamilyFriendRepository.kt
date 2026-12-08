
package com.example.finalproject_fall26.data.repository

import android.net.Uri
import com.example.finalproject_fall26.data.local.FamilyFriendDao
import com.example.finalproject_fall26.data.local.FamilyFriendFileManager
import com.example.finalproject_fall26.data.model.FamilyFriend

class FamilyFriendRepository(
    private val familyFriendDao: FamilyFriendDao,
    private val fileManager: FamilyFriendFileManager
) {

    // Save a family member's photo, audio, and details
    suspend fun addFamilyFriend(
        caregiverUid: String,
        name: String,
        relationship: String,
        pictureUri: Uri,
        audioUri: Uri?
    ): FamilyFriend {

        val savedPicturePath = fileManager.savePicture(pictureUri)
        var savedAudioPath: String? = null

        try {
            if (audioUri != null) {
                savedAudioPath = fileManager.saveAudio(audioUri)
            }

            val friend = FamilyFriend(
                caregiverUid = caregiverUid,
                name = name,
                relationship = relationship,
                picturePath = savedPicturePath,
                audioGreetingPath = savedAudioPath
            )
            val insertedId = familyFriendDao.insertFamilyFriend(friend)

            return friend.copy(id = insertedId.toInt())


        } catch (e: Exception) {
            fileManager.deleteFile(savedPicturePath)
            fileManager.deleteFile(savedAudioPath)
            throw e
        }
    }

    // Retrieve all family members for a caregiver
    suspend fun getFamilyFriends(
        caregiverUid: String
    ): List<FamilyFriend> {
        return familyFriendDao.getFamilyFriends(caregiverUid)
    }

    // Retrieve one family member
    suspend fun getFamilyFriendById(
        friendId: Int,
        caregiverUid: String
    ): FamilyFriend? {
        return familyFriendDao.getFamilyFriendById(friendId, caregiverUid)
    }

    // Insert an existing family member record
    suspend fun insertFamilyFriend(friend: FamilyFriend) {
        familyFriendDao.insertFamilyFriend(friend)
    }

    // Delete a family member record
    suspend fun deleteFamilyFriend(friend: FamilyFriend) {
        familyFriendDao.deleteFamilyFriend(friend)
    }

    suspend fun deleteFamilyFriendById(
        friendId: Int,
        caregiverUid: String
    ) {
        familyFriendDao.deleteFamilyFriendById(friendId, caregiverUid)
    }
}
