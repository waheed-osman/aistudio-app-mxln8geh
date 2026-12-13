package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "custom_stories")
data class CustomStoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val moralOrAuthor: String,
    val content: String,
    val coverImagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Dao
interface CustomStoryDao {
    @Query("SELECT * FROM custom_stories ORDER BY createdAt DESC")
    fun observeAllStories(): Flow<List<CustomStoryEntity>>

    @Query("SELECT * FROM custom_stories WHERE id = :storyId LIMIT 1")
    fun observeStoryById(storyId: Long): Flow<CustomStoryEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: CustomStoryEntity): Long

    @Query("DELETE FROM custom_stories WHERE id = :storyId")
    suspend fun deleteStoryById(storyId: Long)
}

@Database(entities = [CustomStoryEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customStoryDao(): CustomStoryDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "falful_library.db"
                ).build().also { instance = it }
            }
        }
    }
}
