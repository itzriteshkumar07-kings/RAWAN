package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "rawan_saved")
data class RawanSavedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,               // "CHAT", "SECURITY", "PERFORMANCE", "BLUEPRINT"
    val title: String,              // Human-readable title or language label
    val timestamp: Long = System.currentTimeMillis(),
    val inputCode: String = "",     // Input code block if analyzed
    val outputResponse: String      // Markdown analysis, chat, or design findings
)

@Dao
interface RawanDao {
    @Query("SELECT * FROM rawan_saved ORDER BY timestamp DESC")
    fun getAllSaved(): Flow<List<RawanSavedEntity>>

    @Query("SELECT * FROM rawan_saved WHERE type = :type ORDER BY timestamp DESC")
    fun getSavedByType(type: String): Flow<List<RawanSavedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaved(entity: RawanSavedEntity): Long

    @Query("DELETE FROM rawan_saved WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM rawan_saved")
    suspend fun deleteAll()
}

@Database(entities = [RawanSavedEntity::class], version = 1, exportSchema = false)
abstract class RawanDatabase : RoomDatabase() {
    abstract fun rawanDao(): RawanDao

    companion object {
        @Volatile
        private var INSTANCE: RawanDatabase? = null

        fun getDatabase(context: Context): RawanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RawanDatabase::class.java,
                    "rawan_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
