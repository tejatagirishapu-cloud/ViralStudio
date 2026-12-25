package com.viralstudio.app.data.local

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

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryId: String,
    val languageCode: String,
    val durationSec: Int,
    val sceneCount: Int,
    val status: String,
    val isSample: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val categoryId: String,
    val languageCode: String,
    val durationSec: Int,
    val hook: String,
    val fullStory: String,
    val scenesJson: String,
    val endingCta: String,
    val sourceLabel: String
)

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String,
    val artStyle: String,
    val faceTraits: String,
    val hairstyle: String,
    val clothing: String,
    val accessories: String,
    val referenceImagePath: String,
    val seedNumber: Long,
    val isLocked: Boolean,
    val isSample: Boolean,
    val createdAtMillis: Long
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface StoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: StoryEntity): Long

    @Query("SELECT * FROM stories WHERE projectId = :projectId LIMIT 1")
    suspend fun getByProjectId(projectId: Long): StoryEntity?

    @Query("DELETE FROM stories WHERE projectId = :projectId")
    suspend fun deleteByProjectId(projectId: Long)
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Query("SELECT COUNT(*) FROM characters")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CharacterEntity): Long

    @Query("UPDATE characters SET isLocked = :locked WHERE id = :id")
    suspend fun updateLock(id: Long, locked: Boolean)

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Database(
    entities = [ProjectEntity::class, StoryEntity::class, CharacterEntity::class],
    version = 3,
    exportSchema = false
)
abstract class ViralStudioDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun storyDao(): StoryDao
    abstract fun characterDao(): CharacterDao

    companion object {
        @Volatile
        private var INSTANCE: ViralStudioDatabase? = null

        fun getInstance(context: Context): ViralStudioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ViralStudioDatabase::class.java,
                    "viral_studio.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
