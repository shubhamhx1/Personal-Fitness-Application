package com.example.data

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

@Entity(tableName = "recomp_kv_store")
data class RecompKvEntity(
    @PrimaryKey val key: String,
    val jsonValue: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface RecompKvDao {
    @Query("SELECT * FROM recomp_kv_store")
    fun observeAll(): Flow<List<RecompKvEntity>>

    @Query("SELECT * FROM recomp_kv_store WHERE `key` = :key LIMIT 1")
    suspend fun getByKey(key: String): RecompKvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: RecompKvEntity)

    @Query("DELETE FROM recomp_kv_store")
    suspend fun clearAll()
}

@Database(entities = [RecompKvEntity::class], version = 1, exportSchema = false)
abstract class RecompDatabase : RoomDatabase() {
    abstract fun recompKvDao(): RecompKvDao

    companion object {
        @Volatile
        private var INSTANCE: RecompDatabase? = null

        fun getInstance(context: Context): RecompDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecompDatabase::class.java,
                    "shubham_recomp.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
