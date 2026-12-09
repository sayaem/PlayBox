package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToQueue
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.MediaType
import com.example.domain.model.PlaylistSummary

data class MediaDetailsPayload(
  val id: Long,
  val mediaType: MediaType,
  val title: String,
  val subtitle: String,
  val durationMs: Long,
  val folderName: String,
  val extraInfo: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaOptionsBottomSheet(
  payload: MediaDetailsPayload,
  isFavourite: Boolean,
  onDismiss: () -> Unit,
  onPlay: () -> Unit,
  onPlayNext: (() -> Unit)? = null,
  onAddToQueue: (() -> Unit)? = null,
  onToggleFavourite: () -> Unit,
  onAddToPlaylist: (() -> Unit)?,
  onShowInfo: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("media_options_sheet"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
        Text(
          text = payload.title,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = payload.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      ListItem(
        headlineContent = { Text("Play Now", style = MaterialTheme.typography.titleSmall) },
        leadingContent = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
        modifier = Modifier.clickable {
          onPlay()
          onDismiss()
        },
      )

      if (onPlayNext != null) {
        ListItem(
          headlineContent = { Text("Play Next", style = MaterialTheme.typography.titleSmall) },
          leadingContent = {
            Icon(Icons.AutoMirrored.Rounded.PlaylistPlay, contentDescription = null)
          },
          modifier = Modifier.clickable {
            onPlayNext()
            onDismiss()
          },
        )
      }

      if (onAddToQueue != null) {
        ListItem(
          headlineContent = { Text("Add to Queue", style = MaterialTheme.typography.titleSmall) },
          leadingContent = { Icon(Icons.Rounded.AddToQueue, contentDescription = null) },
          modifier = Modifier.clickable {
            onAddToQueue()
            onDismiss()
          },
        )
      }

      ListItem(
        headlineContent = {
          Text(
            text = if (isFavourite) "Remove from Favourites" else "Add to Favourites",
            style = MaterialTheme.typography.titleSmall,
          )
        },
        leadingContent = {
          Icon(
            imageVector =
              if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = null,
          )
        },
        modifier = Modifier.clickable {
          onToggleFavourite()
          onDismiss()
        },
      )

      if (onAddToPlaylist != null) {
        ListItem(
          headlineContent = { Text("Add to Playlist", style = MaterialTheme.typography.titleSmall) },
          leadingContent = {
            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = null)
          },
          modifier = Modifier.clickable {
            onDismiss()
            onAddToPlaylist()
          },
        )
      }

      ListItem(
        headlineContent = { Text("File Details", style = MaterialTheme.typography.titleSmall) },
        leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
        modifier = Modifier.clickable {
          onDismiss()
          onShowInfo()
        },
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(
  playlists: List<PlaylistSummary>,
  onDismiss: () -> Unit,
  onSelectPlaylist: (Long) -> Unit,
  onCreateNewPlaylistClick: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = Modifier.testTag("add_to_playlist_sheet"),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Add to Playlist",
          style = MaterialTheme.typography.titleLarge,
        )
        TextButton(
          onClick = onCreateNewPlaylistClick,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null)
          Text("New", style = MaterialTheme.typography.labelLarge)
        }
      }

      if (playlists.isEmpty()) {
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
          Text(
            text = "No playlists yet. Create your first playlist to organize songs.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
          items(playlists, key = { it.id }) { playlist ->
            ListItem(
              headlineContent = { Text(playlist.name, style = MaterialTheme.typography.titleSmall) },
              supportingContent = {
                Text("${playlist.trackCount} tracks", style = MaterialTheme.typography.bodyMedium)
              },
              leadingContent = {
                Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null)
              },
              modifier = Modifier.clickable {
                onSelectPlaylist(playlist.id)
                onDismiss()
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun CreatePlaylistDialog(
  onDismiss: () -> Unit,
  onCreate: (String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  val trimmed = name.trim()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create Playlist", style = MaterialTheme.typography.titleLarge) },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        textStyle = MaterialTheme.typography.bodyLarge,
        label = { Text("Playlist name", style = MaterialTheme.typography.bodyMedium) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("create_playlist_input"),
      )
    },
    confirmButton = {
      Button(
        onClick = {
          if (trimmed.isNotEmpty()) {
            onCreate(trimmed)
            onDismiss()
          }
        },
        enabled = trimmed.isNotEmpty(),
        modifier = Modifier.minimumInteractiveComponentSize().testTag("create_playlist_confirm"),
      ) {
        Text("Create", style = MaterialTheme.typography.labelLarge)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text("Cancel", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaybackSpeedDialog(
  currentSpeed: Float,
  onDismiss: () -> Unit,
  onSelectSpeed: (Float) -> Unit,
) {
  val presets = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Playback Speed", style = MaterialTheme.typography.titleLarge) },
    text = {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        presets.forEach { speed ->
          FilterChip(
            selected = currentSpeed == speed,
            onClick = {
              onSelectSpeed(speed)
              onDismiss()
            },
            label = { Text("${speed}x", style = MaterialTheme.typography.labelMedium) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("speed_chip_$speed"),
          )
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text("Close", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

@Composable
fun MediaInfoDialog(
  payload: MediaDetailsPayload,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Media Details", style = MaterialTheme.typography.titleLarge) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Title: ${payload.title}", style = MaterialTheme.typography.bodyLarge)
        Text("Artist / Source: ${payload.subtitle}", style = MaterialTheme.typography.bodyMedium)
        Text(
          "Duration: ${formatDurationMs(payload.durationMs)}",
          style = MaterialTheme.typography.bodyMedium,
        )
        Text("Folder: ${payload.folderName}", style = MaterialTheme.typography.bodyMedium)
        if (payload.extraInfo.isNotBlank()) {
          Text(payload.extraInfo, style = MaterialTheme.typography.bodyMedium)
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
        Text("Done", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.settings_privacy_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.settings_privacy_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("privacy_dialog_close"),
      ) {
        Text("Close", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}

@Composable
fun AboutPlayBoxDialog(onDismiss: () -> Unit) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = stringResource(R.string.settings_about_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "PlayBox v1.0 (1)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = stringResource(R.string.tagline),
          style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Unified local audio & video player powered by Jetpack Compose and AndroidX Media3.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.minimumInteractiveComponentSize().testTag("about_dialog_close"),
      ) {
        Text("Close", style = MaterialTheme.typography.labelLarge)
      }
    },
  )
}
