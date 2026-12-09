package com.example.core.common

import android.net.Uri
import java.util.Locale

sealed class StreamValidationResult {
  data class Valid(
    val normalizedUrl: String,
    val title: String,
    val formatLabel: String,
  ) : StreamValidationResult()

  data class Invalid(val reason: String) : StreamValidationResult()
}

object StreamUrlValidator {
  private val unsupportedWatchDomains =
    setOf(
      "youtube.com",
      "youtu.be",
      "vimeo.com",
      "netflix.com",
      "primevideo.com",
      "disneyplus.com",
      "hulu.com",
      "tiktok.com",
      "instagram.com",
      "facebook.com",
      "twitch.tv",
      "dailymotion.com",
    )

  private val directMediaExtensions =
    setOf("mp4", "m4v", "m3u8", "mpd", "mkv", "webm", "mov", "ts", "3gp", "avi", "flv", "aac", "mp3")

  fun validate(rawInput: String): StreamValidationResult {
    val trimmed = rawInput.trim()
    if (trimmed.isBlank()) {
      return StreamValidationResult.Invalid("Paste or enter a direct video or stream URL.")
    }

    val uri = runCatching { Uri.parse(trimmed) }.getOrNull()
      ?: return StreamValidationResult.Invalid("This URL could not be parsed.")

    val scheme = uri.scheme?.lowercase(Locale.ROOT).orEmpty()
    if (scheme != "http" && scheme != "https") {
      return StreamValidationResult.Invalid(
        "Only http:// and https:// stream URLs are supported."
      )
    }

    val host = uri.host?.lowercase(Locale.ROOT)?.removePrefix("www.").orEmpty()
    if (host.isBlank() || !host.contains('.')) {
      return StreamValidationResult.Invalid("Enter a complete network URL with a valid host.")
    }

    val pathLower = uri.path?.lowercase(Locale.ROOT).orEmpty()
    val queryLower = uri.query?.lowercase(Locale.ROOT).orEmpty()
    val ext = pathLower.substringAfterLast('.', "").substringBefore('?')

    val hasKnownWatchDomain =
      unsupportedWatchDomains.any { domain -> host == domain || host.endsWith(".$domain") }

    if (hasKnownWatchDomain && ext !in directMediaExtensions) {
      return StreamValidationResult.Invalid(
        "Website watch pages ($host) are not directly streamable. PlayBox plays direct media URLs (.mp4, .m3u8, .mpd) without bypassing site protections."
      )
    }

    val formatLabel =
      when {
        ext == "m3u8" || pathLower.contains(".m3u8") || queryLower.contains("m3u8") -> "HLS"
        ext == "mpd" || pathLower.contains(".mpd") || queryLower.contains("mpd") -> "DASH"
        ext == "mp4" || ext == "m4v" -> "MP4"
        ext == "mkv" -> "MKV"
        ext == "webm" -> "WebM"
        ext == "mov" -> "MOV"
        ext == "ts" -> "MPEG-TS"
        else -> "Stream"
      }

    val derivedTitle = deriveTitle(uri, host, formatLabel)
    return StreamValidationResult.Valid(
      normalizedUrl = trimmed,
      title = derivedTitle,
      formatLabel = formatLabel,
    )
  }

  private fun deriveTitle(uri: Uri, host: String, formatLabel: String): String {
    val lastSegment =
      uri.lastPathSegment
        ?.substringBefore('?')
        ?.substringBeforeLast('.')
        ?.replace('_', ' ')
        ?.replace('-', ' ')
        ?.trim()
        .orEmpty()

    if (lastSegment.length >= 2 && lastSegment.lowercase(Locale.ROOT) !in setOf("master", "index", "playlist", "manifest")) {
      return lastSegment
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
          word.replaceFirstChar { ch ->
            if (ch.isLowerCase()) ch.titlecase(Locale.ROOT) else ch.toString()
          }
        }
        .take(48)
    }
    return "$host ($formatLabel)"
  }
}
