package com.crochetacademy.crochet_academy.data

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

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val contentId: String,
    val kind: String,
)

@Entity(tableName = "progress", primaryKeys = ["contentId", "stepIndex"])
data class ProgressEntity(
    val contentId: String,
    val stepIndex: Int,
)

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun observe(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE contentId = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM favorites")
    suspend fun clear()
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress")
    fun observe(): Flow<List<ProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProgressEntity)

    @Query("DELETE FROM progress WHERE contentId = :id AND stepIndex = :step")
    suspend fun delete(id: String, step: Int)

    @Query("DELETE FROM progress")
    suspend fun clear()
}

@Database(
    entities = [FavoriteEntity::class, ProgressEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class StudioDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao

    abstract fun progress(): ProgressDao

    companion object {
        @Volatile
        private var instance: StudioDatabase? = null

        fun get(context: Context): StudioDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudioDatabase::class.java,
                    "studio.db",
                ).build().also { instance = it }
            }
        }
    }
}
