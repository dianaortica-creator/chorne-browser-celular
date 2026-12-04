package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [BookmarkEntity::class, HistoryEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class ChorneDatabase : RoomDatabase() {
  abstract fun browserDao(): BrowserDao

  companion object {
    @Volatile private var INSTANCE: ChorneDatabase? = null

    fun getInstance(context: Context): ChorneDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                ChorneDatabase::class.java,
                "chorne_browser.db",
              )
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
