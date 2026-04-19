package com.wang.musicplayer.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Song::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Remove duplicates based on filePath, keeping the record with the smallest id
                db.execSQL(
                    """
                    DELETE FROM songs 
                    WHERE id NOT IN (
                        SELECT MIN(id) 
                        FROM songs 
                        GROUP BY filePath
                    )
                    """.trimIndent()
                )
                // Create the unique index on filePath
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_songs_filePath` ON `songs` (`filePath`)")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "music_player_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
