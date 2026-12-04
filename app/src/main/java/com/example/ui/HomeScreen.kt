package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.ChorneBlueBrand
import com.example.ui.theme.ChorneBluePrimary
import com.example.ui.theme.ChorneCyanAccent
import com.example.ui.theme.ChorneDeepSeekIndigo
import com.example.ui.theme.ChorneGeminiBlue
import com.example.ui.theme.ChorneGoldBookmark
import com.example.ui.theme.ChorneModeAiCrimson
import com.example.ui.theme.ChorneOnGold
import com.example.ui.theme.ChorneRedYouTube
import com.example.ui.theme.ChorneSlateHistory

@Composable
fun HomeScreen(
  searchQuery: String,
  lastVisitedUrl: String,
  bookmarkCount: Int,
  historyCount: Int,
  onSearchQueryChange: (String) -> Unit,
  onSubmitSearch: () -> Unit,
  onOpenUrl: (String) -> Unit,
  onOpenBookmarks: () -> Unit,
  onOpenHistory: () -> Unit,
) {
  val keyboardController = LocalSoftwareKeyboardController.current
  val bgColor = MaterialTheme.colorScheme.background

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(bgColor)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    // Subtle atmospheric radial glow behind the CHORNE header
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                ChorneBlueBrand.copy(alpha = 0.22f),
                ChorneCyanAccent.copy(alpha = 0.08f),
                Color.Transparent,
              ),
            center = Offset(size.width * 0.5f, size.height * 0.20f),
            radius = size.minDimension * 0.75f,
          ),
        center = Offset(size.width * 0.5f, size.height * 0.20f),
        radius = size.minDimension * 0.75f,
      )
    }

    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(36.dp))

      Text(
        text = stringResource(R.string.brand_title),
        style = MaterialTheme.typography.displayLarge,
        color = ChorneBlueBrand,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = stringResource(R.string.home_subtitle),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.92f),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Search / URL Bar Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Surface(
          modifier = Modifier.weight(1f).height(52.dp),
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
          tonalElevation = 4.dp,
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(start = 16.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = stringResource(R.string.search_hint),
                  style = MaterialTheme.typography.bodyLarge,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                textStyle =
                  MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface
                  ),
                cursorBrush = SolidColor(ChorneBlueBrand),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Search,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onSearch = {
                      keyboardController?.hide()
                      onSubmitSearch()
                    }
                  ),
                modifier = Modifier.fillMaxWidth().testTag("search_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChange("") },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Clear,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        Button(
          onClick = {
            keyboardController?.hide()
            onSubmitSearch()
          },
          modifier = Modifier.height(52.dp).testTag("search_button"),
          shape = RoundedCornerShape(26.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ChorneBluePrimary,
              contentColor = Color.White,
            ),
          contentPadding = PaddingValues(horizontal = 20.dp),
        ) {
          Text(
            text = stringResource(R.string.search_button),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Section: ACCESOS RÁPIDOS
      Text(
        text = stringResource(R.string.section_quick_access),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ShortcutPillButton(
          label = stringResource(R.string.shortcut_roblox),
          icon = Icons.Rounded.SportsEsports,
          containerColor = ChorneCyanAccent,
          contentColor = Color.White,
          testTag = "shortcut_roblox",
          modifier = Modifier.weight(1f),
          onClick = { onOpenUrl("https://www.roblox.com") },
        )
        ShortcutPillButton(
          label = stringResource(R.string.shortcut_youtube),
          icon = Icons.Rounded.PlayCircleFilled,
          containerColor = ChorneRedYouTube,
          contentColor = Color.White,
          testTag = "shortcut_youtube",
          modifier = Modifier.weight(1f),
          onClick = { onOpenUrl("https://www.youtube.com") },
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ShortcutPillButton(
          label =
            if (bookmarkCount > 0) "${stringResource(R.string.shortcut_bookmarks)} ($bookmarkCount)"
            else stringResource(R.string.shortcut_bookmarks),
          icon = Icons.Rounded.Bookmark,
          containerColor = ChorneGoldBookmark,
          contentColor = ChorneOnGold,
          testTag = "shortcut_bookmarks",
          modifier = Modifier.weight(1f),
          onClick = onOpenBookmarks,
        )
        ShortcutPillButton(
          label =
            if (historyCount > 0) "${stringResource(R.string.shortcut_history)} ($historyCount)"
            else stringResource(R.string.shortcut_history),
          icon = Icons.Rounded.History,
          containerColor = ChorneSlateHistory,
          contentColor = Color.White,
          testTag = "shortcut_history",
          modifier = Modifier.weight(1f),
          onClick = onOpenHistory,
        )
      }

      Spacer(modifier = Modifier.height(28.dp))

      // Section: INTELIGENCIAS ARTIFICIALES
      Text(
        text = stringResource(R.string.section_ai_shortcuts),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        ShortcutPillButton(
          label = stringResource(R.string.shortcut_gemini),
          icon = Icons.Rounded.AutoAwesome,
          containerColor = ChorneGeminiBlue,
          contentColor = Color.White,
          testTag = "shortcut_gemini",
          modifier = Modifier.weight(1f),
          compact = true,
          onClick = { onOpenUrl("https://gemini.google.com") },
        )
        ShortcutPillButton(
          label = stringResource(R.string.shortcut_mode_ai),
          icon = Icons.Rounded.TravelExplore,
          containerColor = ChorneModeAiCrimson,
          contentColor = Color.White,
          testTag = "shortcut_mode_ai",
          modifier = Modifier.weight(1f),
          compact = true,
          onClick = { onOpenUrl("https://www.google.com/search?udm=50") },
        )
        ShortcutPillButton(
          label = stringResource(R.string.shortcut_deepseek),
          icon = Icons.Rounded.Psychology,
          containerColor = ChorneDeepSeekIndigo,
          contentColor = Color.White,
          testTag = "shortcut_deepseek",
          modifier = Modifier.weight(1f),
          compact = true,
          onClick = { onOpenUrl("https://chat.deepseek.com") },
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      AnimatedVisibility(
        visible = lastVisitedUrl.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
          modifier =
            Modifier.fillMaxWidth()
              .minimumInteractiveComponentSize()
              .testTag("resume_last_url_chip")
              .clickable { onOpenUrl(lastVisitedUrl) },
        ) {
          Text(
            text = stringResource(R.string.status_ready, lastVisitedUrl),
            style = MaterialTheme.typography.labelSmall,
            color = ChorneBlueBrand,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}

@Composable
private fun ShortcutPillButton(
  label: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  testTag: String,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  onClick: () -> Unit,
) {
  Button(
    onClick = onClick,
    modifier = modifier.height(50.dp).testTag(testTag),
    shape = RoundedCornerShape(16.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = containerColor,
        contentColor = contentColor,
      ),
    contentPadding =
      PaddingValues(
        horizontal = if (compact) 8.dp else 14.dp,
        vertical = 8.dp,
      ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      modifier = Modifier.size(if (compact) 16.dp else 18.dp),
    )
    Spacer(modifier = Modifier.width(if (compact) 5.dp else 8.dp))
    Text(
      text = label,
      style =
        if (compact) MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
        else MaterialTheme.typography.labelLarge,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}
