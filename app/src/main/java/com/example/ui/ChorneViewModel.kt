package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BookmarkEntity
import com.example.data.BrowserRepository
import com.example.data.ChorneDatabase
import com.example.data.HistoryEntity
import com.example.data.UrlResolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BrowserSheetType {
  BOOKMARKS,
  HISTORY,
}

data class ChorneUiState(
  val searchQuery: String = "",
  val isBrowserOpen: Boolean = false,
  val requestedUrl: String = "",
  val loadTrigger: Long = 0L,
  val currentUrl: String = "",
  val pageTitle: String = "",
  val loadProgress: Int = 0,
  val isLoading: Boolean = false,
  val canGoBack: Boolean = false,
  val canGoForward: Boolean = false,
  val errorMessage: String? = null,
  val activeSheet: BrowserSheetType? = null,
  val lastVisitedUrl: String = "",
)

class ChorneViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: BrowserRepository =
    BrowserRepository(
      dao = ChorneDatabase.getInstance(application).browserDao(),
      context = application,
    )

  private val _uiState = MutableStateFlow(ChorneUiState())
  val uiState: StateFlow<ChorneUiState> = _uiState.asStateFlow()

  val bookmarks: StateFlow<List<BookmarkEntity>> =
    repository.bookmarks.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val history: StateFlow<List<HistoryEntity>> =
    repository.history.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = emptyList(),
    )

  val isCurrentPageBookmarked: StateFlow<Boolean> =
    combine(_uiState, bookmarks) { state, savedBookmarks ->
        val activeUrl = state.currentUrl.ifBlank { state.requestedUrl }.trim()
        activeUrl.isNotEmpty() && savedBookmarks.any { it.url == activeUrl }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false,
      )

  init {
    viewModelScope.launch { repository.ensureDefaultBookmarks() }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
  }

  fun submitSearchOrUrl(rawInput: String = _uiState.value.searchQuery) {
    val resolved = UrlResolver.resolveInputToUrl(rawInput)
    if (resolved.isNotEmpty()) {
      openUrl(resolved)
    }
  }

  fun openUrl(url: String) {
    val cleanUrl = url.trim()
    if (cleanUrl.isEmpty()) return
    _uiState.update { state ->
      state.copy(
        searchQuery = cleanUrl,
        isBrowserOpen = true,
        requestedUrl = cleanUrl,
        loadTrigger = state.loadTrigger + 1L,
        currentUrl = cleanUrl,
        pageTitle = "",
        loadProgress = 10,
        isLoading = true,
        errorMessage = null,
        activeSheet = null,
        lastVisitedUrl = cleanUrl,
      )
    }
    viewModelScope.launch { repository.addHistoryEntry(cleanUrl, cleanUrl) }
  }

  fun closeBrowserToHome() {
    _uiState.update { state ->
      state.copy(
        isBrowserOpen = false,
        isLoading = false,
        loadProgress = 0,
        errorMessage = null,
      )
    }
  }

  fun openSheet(type: BrowserSheetType) {
    _uiState.update { it.copy(activeSheet = type) }
  }

  fun dismissSheet() {
    _uiState.update { it.copy(activeSheet = null) }
  }

  fun toggleCurrentBookmark() {
    val state = _uiState.value
    val urlToSave = state.currentUrl.ifBlank { state.requestedUrl }.trim()
    if (urlToSave.isEmpty()) return
    val titleToSave = state.pageTitle.ifBlank { urlToSave }
    val currentlySaved = isCurrentPageBookmarked.value
    viewModelScope.launch {
      repository.toggleBookmark(
        url = urlToSave,
        title = titleToSave,
        currentlyBookmarked = currentlySaved,
      )
    }
  }

  fun removeBookmark(url: String) {
    viewModelScope.launch { repository.removeBookmark(url) }
  }

  fun deleteHistoryEntry(id: Long) {
    viewModelScope.launch { repository.deleteHistoryItem(id) }
  }

  fun clearHistory() {
    viewModelScope.launch { repository.clearHistory() }
  }

  fun onWebPageStarted(url: String) {
    _uiState.update { state ->
      state.copy(
        currentUrl = url,
        lastVisitedUrl = url,
        isLoading = true,
        errorMessage = null,
      )
    }
  }

  fun onWebPageFinished(url: String, title: String?) {
    val cleanUrl = url.trim()
    val cleanTitle = title?.trim().orEmpty()
    _uiState.update { state ->
      state.copy(
        currentUrl = cleanUrl.ifBlank { state.currentUrl },
        pageTitle = cleanTitle.ifBlank { state.pageTitle },
        isLoading = false,
        loadProgress = 100,
        lastVisitedUrl = cleanUrl.ifBlank { state.lastVisitedUrl },
      )
    }
    if (cleanUrl.isNotBlank()) {
      viewModelScope.launch { repository.addHistoryEntry(cleanUrl, cleanTitle) }
    }
  }

  fun onWebProgressChanged(progress: Int) {
    _uiState.update { state ->
      state.copy(
        loadProgress = progress,
        isLoading = progress in 1..99,
      )
    }
  }

  fun onWebTitleReceived(title: String?) {
    val cleanTitle = title?.trim().orEmpty()
    if (cleanTitle.isNotEmpty()) {
      _uiState.update { it.copy(pageTitle = cleanTitle) }
    }
  }

  fun onWebNavigationStateChanged(canGoBack: Boolean, canGoForward: Boolean) {
    _uiState.update { it.copy(canGoBack = canGoBack, canGoForward = canGoForward) }
  }

  fun onWebError(description: String?) {
    _uiState.update {
      it.copy(
        isLoading = false,
        loadProgress = 0,
        errorMessage = description?.takeIf { msg -> msg.isNotBlank() }
          ?: "Error de conexión al cargar la página.",
      )
    }
  }

  fun clearWebError() {
    _uiState.update { it.copy(errorMessage = null) }
  }
}
