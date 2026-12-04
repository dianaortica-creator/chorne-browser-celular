package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BrowserScreen
import com.example.ui.BrowserSheetType
import com.example.ui.ChorneViewModel
import com.example.ui.HomeScreen
import com.example.ui.SavedListSheet
import com.example.ui.theme.ChorneBrowserTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    setContent {
      ChorneBrowserTheme(darkTheme = true) {
        val viewModel: ChorneViewModel = viewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
        val history by viewModel.history.collectAsStateWithLifecycle()
        val isBookmarked by viewModel.isCurrentPageBookmarked.collectAsStateWithLifecycle()

        Crossfade(
          targetState = uiState.isBrowserOpen,
          animationSpec = tween(durationMillis = 220),
          label = "browser_home_transition",
        ) { browserOpen ->
          if (browserOpen) {
            BrowserScreen(
              requestedUrl = uiState.requestedUrl,
              loadTrigger = uiState.loadTrigger,
              currentUrl = uiState.currentUrl,
              loadProgress = uiState.loadProgress,
              isLoading = uiState.isLoading,
              canGoBack = uiState.canGoBack,
              canGoForward = uiState.canGoForward,
              isBookmarked = isBookmarked,
              errorMessage = uiState.errorMessage,
              onNavigateUrl = viewModel::submitSearchOrUrl,
              onCloseToHome = viewModel::closeBrowserToHome,
              onToggleBookmark = viewModel::toggleCurrentBookmark,
              onOpenBookmarks = { viewModel.openSheet(BrowserSheetType.BOOKMARKS) },
              onPageStarted = viewModel::onWebPageStarted,
              onPageFinished = viewModel::onWebPageFinished,
              onProgressChanged = viewModel::onWebProgressChanged,
              onTitleReceived = viewModel::onWebTitleReceived,
              onNavigationStateChanged = viewModel::onWebNavigationStateChanged,
              onWebError = viewModel::onWebError,
              onClearError = viewModel::clearWebError,
            )
          } else {
            HomeScreen(
              searchQuery = uiState.searchQuery,
              lastVisitedUrl = uiState.lastVisitedUrl,
              bookmarkCount = bookmarks.size,
              historyCount = history.size,
              onSearchQueryChange = viewModel::onSearchQueryChange,
              onSubmitSearch = { viewModel.submitSearchOrUrl() },
              onOpenUrl = viewModel::openUrl,
              onOpenBookmarks = { viewModel.openSheet(BrowserSheetType.BOOKMARKS) },
              onOpenHistory = { viewModel.openSheet(BrowserSheetType.HISTORY) },
            )
          }
        }

        uiState.activeSheet?.let { sheetType ->
          SavedListSheet(
            sheetType = sheetType,
            bookmarks = bookmarks,
            history = history,
            onDismiss = viewModel::dismissSheet,
            onSelectUrl = viewModel::openUrl,
            onDeleteBookmark = viewModel::removeBookmark,
            onDeleteHistoryItem = viewModel::deleteHistoryEntry,
            onClearHistory = viewModel::clearHistory,
          )
        }
      }
    }
  }
}
