
package com.example.finalproject_fall26.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.finalproject_fall26.data.model.FamilyFriend

/**
 * Room Database singleton class for KINDEV.
 */
@Database(
    entities = [FamilyFriend::class],
    version = 1,
    exportSchema = false
)
abstract class FamilyFriendDatabase : RoomDatabase() {

    abstract fun familyFriendDao(): FamilyFriendDao

    companion object {

        @Volatile
        private var INSTANCE: FamilyFriendDatabase? = null

        fun getDatabase(context: Context): FamilyFriendDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FamilyFriendDatabase::class.java,
                    "family_friends_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
