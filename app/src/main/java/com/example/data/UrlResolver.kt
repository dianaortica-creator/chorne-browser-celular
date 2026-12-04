package com.example.data

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object UrlResolver {
  fun resolveInputToUrl(rawInput: String): String {
    val text = rawInput.trim()
    if (text.isEmpty()) return ""
    return when {
      text.startsWith("http://", ignoreCase = true) ||
        text.startsWith("https://", ignoreCase = true) -> text
      text.contains('.') && !text.contains(' ') -> "https://$text"
      else -> {
        val encoded = URLEncoder.encode(text, StandardCharsets.UTF_8.name())
        "https://www.google.com/search?q=$encoded"
      }
    }
  }
}
