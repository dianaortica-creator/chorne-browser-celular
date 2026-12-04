package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BrowserDao {

  @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
  fun getAllBookmarks(): Flow<List<BookmarkEntity>>

  @Query("SELECT COUNT(*) FROM bookmarks")
  suspend fun getBookmarkCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBookmarks(bookmarks: List<BookmarkEntity>)

  @Query("DELETE FROM bookmarks WHERE url = :url")
  suspend fun deleteBookmarkByUrl(url: String)

  @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 100")
  fun getRecentHistory(): Flow<List<HistoryEntity>>

  @Query("SELECT * FROM history ORDER BY visitedAt DESC LIMIT 1")
  suspend fun getLatestHistoryEntry(): HistoryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHistory(entry: HistoryEntity)

  @Query("DELETE FROM history WHERE id = :id")
  suspend fun deleteHistoryById(id: Long)

  @Query("DELETE FROM history")
  suspend fun clearHistory()

  @Query(
    "DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY visitedAt DESC LIMIT 100)"
  )
  suspend fun trimHistoryToLatest100()
}
