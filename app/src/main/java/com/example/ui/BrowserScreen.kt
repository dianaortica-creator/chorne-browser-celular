package com.example.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.ChorneBlueBrand
import com.example.ui.theme.ChorneGoldBookmark

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserScreen(
  requestedUrl: String,
  loadTrigger: Long,
  currentUrl: String,
  loadProgress: Int,
  isLoading: Boolean,
  canGoBack: Boolean,
  canGoForward: Boolean,
  isBookmarked: Boolean,
  errorMessage: String?,
  onNavigateUrl: (String) -> Unit,
  onCloseToHome: () -> Unit,
  onToggleBookmark: () -> Unit,
  onOpenBookmarks: () -> Unit,
  onPageStarted: (String) -> Unit,
  onPageFinished: (String, String?) -> Unit,
  onProgressChanged: (Int) -> Unit,
  onTitleReceived: (String?) -> Unit,
  onNavigationStateChanged: (Boolean, Boolean) -> Unit,
  onWebError: (String?) -> Unit,
  onClearError: () -> Unit,
) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var webViewGeneration by remember { mutableIntStateOf(0) }
  var useSoftwareLayer by remember { mutableStateOf(false) }
  var rendererCrashCount by remember { mutableIntStateOf(0) }
  var pendingRecoveryUrl by remember { mutableStateOf<String?>(null) }
  var lastHandledTrigger by remember { mutableLongStateOf(-1L) }
  var addressInput by remember(currentUrl) { mutableStateOf(currentUrl.ifBlank { requestedUrl }) }
  var fullscreenCustomView by remember { mutableStateOf<View?>(null) }
  var fullscreenCallback by remember {
    mutableStateOf<WebChromeClient.CustomViewCallback?>(null)
  }

  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val rendererCrashedMsg = stringResource(R.string.web_renderer_crashed_message)

  BackHandler {
    val customView = fullscreenCustomView
    if (customView != null) {
      fullscreenCallback?.onCustomViewHidden()
      fullscreenCustomView = null
      fullscreenCallback = null
      return@BackHandler
    }
    val wv = webViewRef
    if (wv != null && wv.canGoBack()) {
      wv.goBack()
    } else {
      onCloseToHome()
    }
  }

  LaunchedEffect(requestedUrl, loadTrigger, webViewRef, webViewGeneration, pendingRecoveryUrl) {
    val wv = webViewRef ?: return@LaunchedEffect
    val recoveryUrl = pendingRecoveryUrl
    if (!recoveryUrl.isNullOrBlank()) {
      pendingRecoveryUrl = null
      lastHandledTrigger = loadTrigger
      addressInput = recoveryUrl
      wv.loadUrl(recoveryUrl)
    } else if (requestedUrl.isNotBlank() && loadTrigger != lastHandledTrigger) {
      lastHandledTrigger = loadTrigger
      addressInput = requestedUrl
      wv.loadUrl(requestedUrl)
    }
  }

  DisposableEffect(lifecycleOwner, webViewRef) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
        Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  DisposableEffect(webViewGeneration) {
    onDispose {
      webViewRef?.let { wv ->
        wv.stopLoading()
        (wv.parent as? ViewGroup)?.removeView(wv)
        wv.destroy()
      }
      webViewRef = null
    }
  }

  Column(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .imePadding()
  ) {
    // Browser Top Chrome
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = {
                val wv = webViewRef
                if (wv != null && wv.canGoBack()) wv.goBack()
              },
              enabled = canGoBack,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("web_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
              )
            }

            IconButton(
              onClick = {
                val wv = webViewRef
                if (wv != null && wv.canGoForward()) wv.goForward()
              },
              enabled = canGoForward,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("web_forward_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = stringResource(R.string.cd_forward),
              )
            }

            IconButton(
              onClick = {
                val wv = webViewRef
                if (wv == null) {
                  rendererCrashCount = 0
                  pendingRecoveryUrl = currentUrl.ifBlank { requestedUrl }
                  onClearError()
                  webViewGeneration++
                } else if (isLoading) {
                  wv.stopLoading()
                } else {
                  onClearError()
                  wv.reload()
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("web_reload_button"),
            ) {
              Icon(
                imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription =
                  stringResource(if (isLoading) R.string.cd_stop else R.string.cd_reload),
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onToggleBookmark,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("web_bookmark_button"),
            ) {
              Icon(
                imageVector =
                  if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription =
                  stringResource(
                    if (isBookmarked) R.string.cd_bookmark_remove else R.string.cd_bookmark_add
                  ),
                tint =
                  if (isBookmarked) ChorneGoldBookmark
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Button(
              onClick = onCloseToHome,
              modifier = Modifier.height(40.dp).testTag("web_home_button"),
              shape = RoundedCornerShape(14.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant,
                  contentColor = MaterialTheme.colorScheme.onSurface,
                ),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = stringResource(R.string.cd_home),
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.action_home),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Address / Omni-bar inside browser
        val isHttps = (currentUrl.ifBlank { requestedUrl }).startsWith("https://", ignoreCase = true)
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
          modifier = Modifier.fillMaxWidth().height(42.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (isHttps) Icons.Rounded.Lock else Icons.Rounded.Public,
              contentDescription =
                stringResource(
                  if (isHttps) R.string.cd_secure_site else R.string.cd_insecure_site
                ),
              tint =
                if (isHttps) ChorneBlueBrand else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
              BasicTextField(
                value = addressInput,
                onValueChange = { addressInput = it },
                singleLine = true,
                textStyle =
                  MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                  ),
                cursorBrush = SolidColor(ChorneBlueBrand),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onGo = {
                      keyboardController?.hide()
                      focusManager.clearFocus()
                      onNavigateUrl(addressInput)
                    }
                  ),
                modifier = Modifier.fillMaxWidth().testTag("web_address_input"),
              )
            }
            if (addressInput.isNotEmpty()) {
              IconButton(
                onClick = { addressInput = "" },
                modifier = Modifier.size(32.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.cd_clear_search),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(15.dp),
                )
              }
            }
          }
        }
      }
    }

    if (isLoading && loadProgress in 1..99) {
      LinearProgressIndicator(
        progress = { loadProgress / 100f },
        modifier = Modifier.fillMaxWidth().height(3.dp),
        color = ChorneBlueBrand,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
      )
    }

    // Main WebView Content + Optional Fullscreen Video + Error Overlay
    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      key(webViewGeneration) {
        AndroidView(
          modifier = Modifier.fillMaxSize().testTag("chorne_webview"),
          factory = { ctx ->
            WebView(ctx).apply {
              layoutParams =
                ViewGroup.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.MATCH_PARENT,
                )

              if (useSoftwareLayer) {
                setLayerType(View.LAYER_TYPE_SOFTWARE, null)
              }

              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
              }

              CookieManager.getInstance().setAcceptCookie(true)
              CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

              settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                mediaPlaybackRequiresUserGesture = false
                setSupportMultipleWindows(false)
                javaScriptCanOpenWindowsAutomatically = false
                allowFileAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
              }

              webViewClient =
                object : WebViewClient() {
                  override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?,
                  ): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme?.lowercase().orEmpty()
                    if (scheme == "http" || scheme == "https") {
                      return false
                    }
                    try {
                      val intent =
                        if (scheme == "intent") {
                          Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
                        } else {
                          Intent(Intent.ACTION_VIEW, uri)
                        }
                      context.startActivity(intent)
                    } catch (_: Exception) {
                      // Ignore unhandled external URL schemes cleanly
                    }
                    return true
                  }

                  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    if (!url.isNullOrBlank()) {
                      onPageStarted(url)
                    }
                    view?.let { onNavigationStateChanged(it.canGoBack(), it.canGoForward()) }
                  }

                  override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    rendererCrashCount = 0
                    if (!url.isNullOrBlank()) {
                      onPageFinished(url, view?.title)
                    }
                    view?.let { onNavigationStateChanged(it.canGoBack(), it.canGoForward()) }
                  }

                  override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?,
                  ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                      onWebError(error?.description?.toString())
                    }
                  }

                  override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?,
                  ): Boolean {
                    view?.let { crashedView ->
                      crashedView.stopLoading()
                      (crashedView.parent as? ViewGroup)?.removeView(crashedView)
                      crashedView.destroy()
                    }
                    if (webViewRef === view) {
                      webViewRef = null
                    }
                    useSoftwareLayer = true
                    rendererCrashCount++
                    if (rendererCrashCount <= 1) {
                      pendingRecoveryUrl = currentUrl.ifBlank { requestedUrl }
                      webViewGeneration++
                    } else {
                      onWebError(rendererCrashedMsg)
                    }
                    return true
                  }
                }

              webChromeClient =
                object : WebChromeClient() {
                  override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    onProgressChanged(newProgress)
                  }

                  override fun onReceivedTitle(view: WebView?, title: String?) {
                    super.onReceivedTitle(view, title)
                    onTitleReceived(title)
                  }

                  override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    fullscreenCustomView = view
                    fullscreenCallback = callback
                  }

                  override fun onHideCustomView() {
                    fullscreenCustomView = null
                    fullscreenCallback = null
                  }
                }

              webViewRef = this
            }
          },
        )
      }

      // Fullscreen video container if page enters fullscreen (e.g., YouTube)
      fullscreenCustomView?.let { customView ->
        AndroidView(
          modifier = Modifier.fillMaxSize().background(Color.Black),
          factory = { ctx ->
            FrameLayout(ctx).apply {
              (customView.parent as? ViewGroup)?.removeView(customView)
              addView(
                customView,
                FrameLayout.LayoutParams(
                  ViewGroup.LayoutParams.MATCH_PARENT,
                  ViewGroup.LayoutParams.MATCH_PARENT,
                ),
              )
            }
          },
        )
      }

      if (errorMessage != null) {
        Surface(
          color = MaterialTheme.colorScheme.background,
          modifier = Modifier.fillMaxSize(),
        ) {
          Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = stringResource(R.string.web_error_title),
              style = MaterialTheme.typography.headlineSmall,
              textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = errorMessage,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              OutlinedButton(
                onClick = onCloseToHome,
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(stringResource(R.string.action_home))
              }
              Button(
                onClick = {
                  onClearError()
                  rendererCrashCount = 0
                  val wv = webViewRef
                  if (wv == null) {
                    pendingRecoveryUrl = currentUrl.ifBlank { requestedUrl }
                    webViewGeneration++
                  } else {
                    wv.reload()
                  }
                },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(16.dp),
              ) {
                Text(stringResource(R.string.web_error_retry))
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
              onClick = onOpenBookmarks,
              modifier = Modifier.height(48.dp),
              shape = RoundedCornerShape(16.dp),
            ) {
              Text(stringResource(R.string.shortcut_bookmarks))
            }
          }
        }
      }
    }
  }
}
