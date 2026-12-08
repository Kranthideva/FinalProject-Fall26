
package com.example.finalproject_fall26.data.local
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.finalproject_fall26.data.model.FamilyFriend

@Dao
interface FamilyFriendDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyFriend(friend: FamilyFriend): Long

    @Query("""
        SELECT * FROM family_friends
        WHERE caregiverUid = :caregiverUid
        ORDER BY createdAt DESC
    """)
    suspend fun getFamilyFriends(caregiverUid: String): List<FamilyFriend>

    @Query("""
        SELECT * FROM family_friends
        WHERE id = :friendId AND caregiverUid = :caregiverUid
        LIMIT 1
    """)
    suspend fun getFamilyFriendById(
        friendId: Int,
        caregiverUid: String
    ): FamilyFriend?

    @Delete
    suspend fun deleteFamilyFriend(friend: FamilyFriend)

    @Query("""
        DELETE FROM family_friends
        WHERE id = :friendId AND caregiverUid = :caregiverUid
    """)
    suspend fun deleteFamilyFriendById(
        friendId: Int,
        caregiverUid: String
    )
}