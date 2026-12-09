package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.common.StreamUrlValidator
import com.example.core.common.StreamValidationResult
import com.example.domain.repository.StreamHistoryRecord
import com.example.ui.components.PlayBoxEmptyState
import com.example.ui.components.SectionHeader
import com.example.ui.theme.PlayBoxDimens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StreamScreen(
  isOnline: Boolean,
  recentStreams: List<StreamHistoryRecord>,
  onPlayStream: (StreamValidationResult.Valid) -> Unit,
  onRemoveRecentStream: (String) -> Unit,
  onClearRecentStreams: () -> Unit,
  modifier: Modifier = Modifier,
) {
  @Suppress("DEPRECATION")
  val clipboardManager = LocalClipboardManager.current
  var urlInput by rememberSaveable { mutableStateOf("") }
  var validationError by remember { mutableStateOf<String?>(null) }

  fun submitUrl(rawUrl: String) {
    when (val result = StreamUrlValidator.validate(rawUrl)) {
      is StreamValidationResult.Valid -> {
        validationError = null
        urlInput = result.normalizedUrl
        onPlayStream(result)
      }
      is StreamValidationResult.Invalid -> {
        validationError = result.reason
      }
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth),
      contentPadding = PaddingValues(top = 10.dp, bottom = 104.dp),
    ) {
      item {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.nav_stream),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onBackground,
            )
          }

          if (!isOnline) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = CircleShape,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WifiOff,
                  contentDescription = "Offline",
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(14.dp),
                )
                Text(
                  text = "Offline",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
          }
        }
      }

      // Direct Stream Input Area (clean borderless dark surface)
      item {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(
                horizontal = PlayBoxDimens.ScreenHorizontalPadding,
                vertical = 14.dp,
              ),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
            value = urlInput,
            onValueChange = {
              urlInput = it
              if (validationError != null) validationError = null
            },
            textStyle = MaterialTheme.typography.bodyLarge,
            placeholder = {
              Text(
                text = stringResource(R.string.stream_url_hint),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
            },
            trailingIcon = {
              if (urlInput.isNotEmpty()) {
                IconButton(
                  onClick = {
                    urlInput = ""
                    validationError = null
                  },
                  modifier =
                    Modifier.minimumInteractiveComponentSize().testTag("stream_clear_button"),
                ) {
                  Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Clear URL")
                }
              }
            },
            isError = validationError != null,
            supportingText =
              validationError?.let { errorMsg ->
                {
                  Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                  )
                }
              },
            singleLine = true,
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
              ),
            keyboardActions = KeyboardActions(onGo = { submitUrl(urlInput) }),
            shape = MaterialTheme.shapes.medium,
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              ),
            modifier = Modifier.fillMaxWidth().testTag("stream_url_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            OutlinedButton(
              onClick = {
                val pasted = clipboardManager.getText()?.text?.trim().orEmpty()
                if (pasted.isNotEmpty()) {
                  urlInput = pasted
                  validationError = null
                } else {
                  validationError = "Clipboard is empty."
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("stream_paste_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentPaste,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Paste", style = MaterialTheme.typography.labelLarge)
            }

            Button(
              onClick = { submitUrl(urlInput) },
              modifier =
                Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("stream_play_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text("Play Stream", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Supported Formats & Honest Limitation Strip
      item {
        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
          modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
        )
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = "Supported Stream Formats",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf("MP4 / M4V", "HLS (.m3u8)", "DASH (.mpd)", "WebM / MKV").forEach { fmt ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.small,
                border =
                  BorderStroke(
                    width = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
                  ),
              ) {
                Text(
                  text = fmt,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
              }
            }
          }
          Text(
            text =
              "PlayBox plays direct HTTP/HTTPS video files and adaptive manifests. Protected DRM portals and embedded website watch pages are not bypassed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
          modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
        )
      }

      // Recent Streams
      item {
        SectionHeader(
          title = "Recent Streams",
          count = recentStreams.size,
          actionLabel = if (recentStreams.isNotEmpty()) "Clear" else null,
          onActionClick = if (recentStreams.isNotEmpty()) onClearRecentStreams else null,
          modifier =
            Modifier.padding(
              start = PlayBoxDimens.ScreenHorizontalPadding,
              end = PlayBoxDimens.ScreenHorizontalPadding,
              top = 14.dp,
              bottom = 6.dp,
            ),
        )
      }

      if (recentStreams.isEmpty()) {
        item {
          PlayBoxEmptyState(
            title = "No recent streams",
            message = "Direct .mp4, .m3u8, or .mpd URLs you open will be saved here for instant replay.",
            icon = Icons.Rounded.Link,
            testTag = "stream_history_empty",
            modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding),
          )
        }
      } else {
        itemsIndexed(recentStreams, key = { _, it -> it.url }) { index, record ->
          RecentStreamRow(
            record = record,
            onPlay = { submitUrl(record.url) },
            onRemove = { onRemoveRecentStream(record.url) },
          )
          if (index < recentStreams.lastIndex) {
            HorizontalDivider(
              thickness = 0.5.dp,
              color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
              modifier = Modifier.padding(start = 74.dp, end = 16.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RecentStreamRow(
  record: StreamHistoryRecord,
  onPlay: () -> Unit,
  onRemove: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onPlay)
        .padding(
          start = PlayBoxDimens.ScreenHorizontalPadding,
          end = 4.dp,
          top = 10.dp,
          bottom = 10.dp,
        )
        .testTag("recent_stream_${record.url.hashCode()}"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      color =
        if (record.formatLabel == "HLS" || record.formatLabel == "DASH") {
          MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
        } else {
          MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        },
      shape = MaterialTheme.shapes.extraSmall,
    ) {
      Text(
        text = record.formatLabel,
        style = MaterialTheme.typography.labelSmall,
        color =
          if (record.formatLabel == "HLS" || record.formatLabel == "DASH") {
            MaterialTheme.colorScheme.tertiary
          } else {
            MaterialTheme.colorScheme.primary
          },
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
      )
    }

    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = record.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = record.url,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    IconButton(
      onClick = onRemove,
      modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
      Icon(
        imageVector = Icons.Rounded.Close,
        contentDescription = "Remove recent stream",
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
