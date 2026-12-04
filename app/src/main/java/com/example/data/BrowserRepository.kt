package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow

class BrowserRepository(
  private val dao: BrowserDao,
  context: Context,
) {
  private val prefs =
    context.applicationContext.getSharedPreferences("chorne_prefs", Context.MODE_PRIVATE)

  val bookmarks: Flow<List<BookmarkEntity>> = dao.getAllBookmarks()
  val history: Flow<List<HistoryEntity>> = dao.getRecentHistory()

  suspend fun ensureDefaultBookmarks() {
    val alreadySeeded = prefs.getBoolean(KEY_BOOKMARKS_SEEDED, false)
    if (!alreadySeeded && dao.getBookmarkCount() == 0) {
      val now = System.currentTimeMillis()
      val defaults =
        listOf(
          BookmarkEntity("https://www.roblox.com", "Roblox", now + 4),
          BookmarkEntity("https://www.youtube.com", "YouTube", now + 3),
          BookmarkEntity("https://gemini.google.com", "Gemini", now + 2),
          BookmarkEntity("https://www.google.com/search?udm=50", "Google Modo IA", now + 1),
          BookmarkEntity("https://chat.deepseek.com", "DeepSeek", now),
        )
      dao.insertBookmarks(defaults)
      prefs.edit().putBoolean(KEY_BOOKMARKS_SEEDED, true).apply()
    } else if (!alreadySeeded) {
      prefs.edit().putBoolean(KEY_BOOKMARKS_SEEDED, true).apply()
    }
  }

  suspend fun toggleBookmark(url: String, title: String, currentlyBookmarked: Boolean): Boolean {
    val cleanUrl = url.trim()
    if (cleanUrl.isEmpty()) return false
    return if (currentlyBookmarked) {
      dao.deleteBookmarkByUrl(cleanUrl)
      false
    } else {
      val displayTitle = title.ifBlank { cleanUrl }
      dao.insertBookmark(BookmarkEntity(url = cleanUrl, title = displayTitle))
      true
    }
  }

  suspend fun removeBookmark(url: String) {
    dao.deleteBookmarkByUrl(url)
  }

  suspend fun addHistoryEntry(url: String, title: String) {
    val cleanUrl = url.trim()
    if (cleanUrl.isEmpty() || cleanUrl == "about:blank") return
    val latest = dao.getLatestHistoryEntry()
    val now = System.currentTimeMillis()
    if (latest != null && latest.url == cleanUrl && (now - latest.visitedAt) < 10_000L) {
      if (title.isNotBlank() && latest.title != title) {
        dao.insertHistory(latest.copy(title = title, visitedAt = now))
      }
      return
    }
    dao.insertHistory(
      HistoryEntity(
        url = cleanUrl,
        title = title.ifBlank { cleanUrl },
        visitedAt = now,
      )
    )
    dao.trimHistoryToLatest100()
  }

  suspend fun deleteHistoryItem(id: Long) {
    dao.deleteHistoryById(id)
  }

  suspend fun clearHistory() {
    dao.clearHistory()
  }

  companion object {
    private const val KEY_BOOKMARKS_SEEDED = "bookmarks_seeded"
  }
}
