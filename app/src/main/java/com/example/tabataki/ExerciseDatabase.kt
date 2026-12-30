package com.example.tabataki

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "exercises")
data class Exercise(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val description: String,
    val focus: String,
    val isCustom: Boolean = false
)

@Dao
interface ExerciseDao {
    @Query("SELECT * FROM exercises")
    fun getAllExercises(): Flow<List<Exercise>>

    @Query("SELECT * FROM exercises")
    suspend fun snapshot(): List<Exercise>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<Exercise>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise)

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Query("DELETE FROM exercises WHERE category = :category")
    suspend fun deleteExercisesByCategory(category: String)
}

@Database(entities = [Exercise::class, Plan::class, Session::class], version = 3, exportSchema = false)
abstract class TabatakiDatabase : RoomDatabase() {
    abstract fun trainingDao(): TrainingDao
    abstract fun exerciseDao(): ExerciseDao

    companion object {
        @Volatile
        private var INSTANCE: TabatakiDatabase? = null

        fun getDatabase(context: Context): TabatakiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TabatakiDatabase::class.java,
                    "tabataki_database"
                )
                    .addMigrations(object : Migration(2, 3) {
                        override fun migrate(db: SupportSQLiteDatabase) {
                            db.execSQL("CREATE TABLE Plan (id INTEGER NOT NULL PRIMARY KEY, json TEXT NOT NULL)")
                            db.execSQL("""CREATE TABLE Session (
                                id TEXT NOT NULL PRIMARY KEY, dayId TEXT NOT NULL, name TEXT NOT NULL,
                                finished INTEGER NOT NULL, seconds INTEGER NOT NULL, meters INTEGER NOT NULL,
                                gpsSeconds INTEGER NOT NULL, reps INTEGER)""")
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
