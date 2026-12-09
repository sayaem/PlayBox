package com.example.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.permissions.MediaPermissionStatus
import com.example.domain.model.AccentPalette
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserPreferences
import com.example.ui.theme.PlayBoxDimens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  preferences: UserPreferences,
  permissionStatus: MediaPermissionStatus,
  isOnline: Boolean,
  isRewardedReady: Boolean,
  isPrivacyOptionsRequired: Boolean,
  onThemeModeSelected: (ThemeMode) -> Unit,
  onAccentPaletteSelected: (AccentPalette) -> Unit,
  onUnlockStudioAccentsClick: () -> Unit,
  onAutoPlayNextChanged: (Boolean) -> Unit,
  onRememberQueueChanged: (Boolean) -> Unit,
  onResumeVideoChanged: (Boolean) -> Unit,
  onOpenSpeedDialog: () -> Unit,
  onRefreshLibrary: () -> Unit,
  onRequestPermissions: () -> Unit,
  onOpenAboutDialog: () -> Unit,
  onOpenPrivacyDialog: () -> Unit,
  onOpenPrivacyOptionsForm: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = PlayBoxDimens.MaxContentWidth),
      contentPadding =
        PaddingValues(
          horizontal = PlayBoxDimens.ScreenHorizontalPadding,
          vertical = PlayBoxDimens.SpaceMd,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Text(
          text = stringResource(R.string.nav_settings),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item {
        SettingsGroupCard(title = "Appearance") {
          Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
              text = "Theme",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf(
                Triple(ThemeMode.SYSTEM, "System", Icons.Rounded.BrightnessAuto),
                Triple(ThemeMode.DARK, "Dark", Icons.Rounded.DarkMode),
                Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
              ).forEach { (mode, label, icon) ->
                FilterChip(
                  selected = preferences.themeMode == mode,
                  onClick = { onThemeModeSelected(mode) },
                  leadingIcon = { Icon(icon, contentDescription = null) },
                  label = { Text(label) },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("theme_chip_${mode.name.lowercase()}"),
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Studio Accent Palette",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              if (!preferences.studioAccentsUnlocked) {
                Text(
                  text = if (isOnline) "Reward Unlock" else "Offline",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(
                AccentPalette.INDIGO to "Indigo",
                AccentPalette.EMERALD to "Emerald",
                AccentPalette.AMETHYST to "Amethyst",
                AccentPalette.SUNSET to "Sunset",
              ).forEach { (palette, label) ->
                val isUnlocked =
                  palette == AccentPalette.INDIGO || preferences.studioAccentsUnlocked
                FilterChip(
                  selected = preferences.accentPalette == palette,
                  enabled = isUnlocked,
                  onClick = { onAccentPaletteSelected(palette) },
                  leadingIcon = {
                    Icon(
                      imageVector = if (isUnlocked) Icons.Rounded.Palette else Icons.Rounded.Lock,
                      contentDescription = null,
                    )
                  },
                  label = { Text(label) },
                  modifier =
                    Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("accent_chip_${palette.name.lowercase()}"),
                )
              }
            }

            if (!preferences.studioAccentsUnlocked && isOnline && isRewardedReady) {
              Spacer(modifier = Modifier.height(10.dp))
              OutlinedButton(
                onClick = onUnlockStudioAccentsClick,
                modifier =
                  Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("unlock_studio_accents_button"),
              ) {
                Text("Watch short ad to unlock Studio Accents")
              }
            }
          }
        }
      }

      item {
        SettingsGroupCard(title = "Audio & Playback") {
          SettingsSwitchItem(
            title = "Auto-play next track",
            subtitle = "Continue seamlessly through the current queue",
            checked = preferences.autoPlayNext,
            onCheckedChange = onAutoPlayNextChanged,
            testTag = "setting_autoplay_switch",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          SettingsSwitchItem(
            title = "Remember playback queue",
            subtitle = "Restore queue order across app sessions",
            checked = preferences.rememberQueue,
            onCheckedChange = onRememberQueueChanged,
            testTag = "setting_remember_queue_switch",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ListItem(
            headlineContent = { Text("Default playback speed") },
            supportingContent = { Text("${preferences.defaultPlaybackSpeed}x") },
            leadingContent = { Icon(Icons.Rounded.Speed, contentDescription = null) },
            trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier =
              Modifier
                .clickable(onClick = onOpenSpeedDialog)
                .testTag("setting_playback_speed_row"),
          )
        }
      }

      item {
        SettingsGroupCard(title = "Video") {
          SettingsSwitchItem(
            title = "Resume video playback",
            subtitle = "Start videos from where you paused last time",
            checked = preferences.resumeVideoPlayback,
            onCheckedChange = onResumeVideoChanged,
            testTag = "setting_resume_video_switch",
          )
        }
      }

      item {
        SettingsGroupCard(title = "Media Library") {
          ListItem(
            headlineContent = { Text("Media permission status") },
            supportingContent = {
              Text(
                when (permissionStatus) {
                  MediaPermissionStatus.GRANTED -> "Audio & Video access granted"
                  MediaPermissionStatus.PARTIAL -> "Partial access — tap to grant all"
                  MediaPermissionStatus.DENIED -> "Tap to grant local media access"
                }
              )
            },
            leadingContent = { Icon(Icons.Rounded.Shield, contentDescription = null) },
            trailingContent = {
              if (permissionStatus != MediaPermissionStatus.GRANTED) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
              }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier =
              Modifier
                .clickable(
                  enabled = permissionStatus != MediaPermissionStatus.GRANTED,
                  onClick = onRequestPermissions,
                )
                .testTag("setting_permission_row"),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ListItem(
            headlineContent = { Text("Rescan device library") },
            supportingContent = {
              Text(
                "Ignores clips under ${preferences.minAudioDurationMs / 1000}s audio / ${preferences.minVideoDurationMs / 1000}s video"
              )
            },
            leadingContent = { Icon(Icons.Rounded.Refresh, contentDescription = null) },
            trailingContent = { Icon(Icons.Rounded.FolderOpen, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier =
              Modifier
                .clickable(onClick = onRefreshLibrary)
                .testTag("setting_rescan_library_row"),
          )
        }
      }

      item {
        SettingsGroupCard(title = "Information & Legal") {
          ListItem(
            headlineContent = { Text(stringResource(R.string.settings_about_title)) },
            supportingContent = { Text("PlayBox v1.0 (1) • Offline-first media player") },
            leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
            trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier =
              Modifier.clickable(onClick = onOpenAboutDialog).testTag("setting_about_row"),
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          ListItem(
            headlineContent = { Text(stringResource(R.string.settings_privacy_title)) },
            supportingContent = { Text("Local-only playback & zero account tracking") },
            leadingContent = { Icon(Icons.Rounded.Policy, contentDescription = null) },
            trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier =
              Modifier.clickable(onClick = onOpenPrivacyDialog).testTag("setting_privacy_row"),
          )
          if (isPrivacyOptionsRequired && isOnline) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            ListItem(
              headlineContent = { Text("Ad Privacy Options") },
              supportingContent = { Text("Manage regional ad consent choices") },
              leadingContent = { Icon(Icons.Rounded.PrivacyTip, contentDescription = null) },
              trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
              colors = ListItemDefaults.colors(containerColor = Color.Transparent),
              modifier =
                Modifier
                  .clickable(onClick = onOpenPrivacyOptionsForm)
                  .testTag("setting_privacy_options_row"),
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(80.dp)) }
    }
  }
}

@Composable
private fun SettingsGroupCard(
  title: String,
  content: @Composable () -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.primary,
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainerLow,
      shape = MaterialTheme.shapes.large,
      modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large),
    ) {
      Column { content() }
    }
  }
}

@Composable
private fun SettingsSwitchItem(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  ListItem(
    headlineContent = { Text(title) },
    supportingContent = { Text(subtitle) },
    trailingContent = {
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag),
      )
    },
    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    modifier = Modifier.clickable { onCheckedChange(!checked) },
  )
}
