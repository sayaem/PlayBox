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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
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
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
  audioCount: Int,
  videoCount: Int,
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
  onOpenEqualizerSheet: () -> Unit,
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
      contentPadding = PaddingValues(top = 10.dp, bottom = 104.dp),
    ) {
      item {
        Column(
          modifier =
            Modifier.padding(
              horizontal = PlayBoxDimens.ScreenHorizontalPadding,
              vertical = 4.dp,
            ),
        ) {
          Text(
            text = stringResource(R.string.nav_settings),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
      }

      // 1. Appearance
      item {
        SettingsSectionHeader(title = "Appearance")
        Column(
          modifier =
            Modifier.padding(
              horizontal = PlayBoxDimens.ScreenHorizontalPadding,
              vertical = 8.dp,
            ),
        ) {
          Text(
            text = "Theme",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
              Triple(ThemeMode.SYSTEM, "System", Icons.Rounded.BrightnessAuto),
              Triple(ThemeMode.DARK, "Obsidian Dark", Icons.Rounded.DarkMode),
              Triple(ThemeMode.LIGHT, "Light", Icons.Rounded.LightMode),
            ).forEach { (mode, label, icon) ->
              FilterChip(
                selected = preferences.themeMode == mode,
                onClick = { onThemeModeSelected(mode) },
                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                modifier =
                  Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("theme_chip_${mode.name.lowercase()}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Studio Accent",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (!preferences.studioAccentsUnlocked) {
              Text(
                text = if (isOnline) "Reward Unlock" else "Offline",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            listOf(
              AccentPalette.INDIGO to "Champagne & Coral",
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
                    modifier = Modifier.size(16.dp),
                  )
                },
                label = { Text(label, style = MaterialTheme.typography.labelMedium) },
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
              Text(
                text = "Watch short ad to unlock Studio Accents",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
        SettingsDivider()
      }

      // 2. Playback
      item {
        SettingsSectionHeader(title = "Playback")
        SettingsSwitchItem(
          title = "Auto-play next track",
          subtitle = "Continue seamlessly through the current queue",
          checked = preferences.autoPlayNext,
          onCheckedChange = onAutoPlayNextChanged,
          testTag = "setting_autoplay_switch",
        )
        SettingsSwitchItem(
          title = "Remember playback queue",
          subtitle = "Restore queue order across app sessions",
          checked = preferences.rememberQueue,
          onCheckedChange = onRememberQueueChanged,
          testTag = "setting_remember_queue_switch",
        )
        ListItem(
          headlineContent = {
            Text("Default playback speed", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text("${preferences.defaultPlaybackSpeed}x", style = MaterialTheme.typography.bodyMedium)
          },
          leadingContent = { Icon(Icons.Rounded.Speed, contentDescription = null) },
          trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
          modifier =
            Modifier
              .clickable(onClick = onOpenSpeedDialog)
              .testTag("setting_playback_speed_row"),
        )
        SettingsDivider()
      }

      // 3. Audio
      item {
        SettingsSectionHeader(title = "Audio")
        ListItem(
          headlineContent = {
            Text("5-Band Equalizer", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text =
                if (preferences.equalizerEnabled) "Active • Custom / Preset EQ"
                else "Tap to configure audio EQ",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingContent = { Icon(Icons.Rounded.Equalizer, contentDescription = null) },
          trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
          modifier =
            Modifier
              .clickable(onClick = onOpenEqualizerSheet)
              .testTag("setting_equalizer_row"),
        )
        ListItem(
          headlineContent = {
            Text("Short audio filter", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text = "Skips recordings shorter than ${preferences.minAudioDurationMs / 1000}s",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingContent = { Icon(Icons.Rounded.Timer, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        SettingsDivider()
      }

      // 4. Video
      item {
        SettingsSectionHeader(title = "Video")
        SettingsSwitchItem(
          title = "Resume video playback",
          subtitle = "Start local videos where you paused last time",
          checked = preferences.resumeVideoPlayback,
          onCheckedChange = onResumeVideoChanged,
          testTag = "setting_resume_video_switch",
        )
        ListItem(
          headlineContent = {
            Text("Short video filter", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text = "Skips clips shorter than ${preferences.minVideoDurationMs / 1000}s",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingContent = { Icon(Icons.Rounded.Timer, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        SettingsDivider()
      }

      // 5. Library
      item {
        SettingsSectionHeader(title = "Library")
        ListItem(
          headlineContent = {
            Text("Rescan device library", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text = "$videoCount videos • $audioCount songs indexed locally",
              style = MaterialTheme.typography.bodyMedium,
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
        SettingsDivider()
      }

      // 6. Storage and permissions
      item {
        SettingsSectionHeader(title = "Storage and permissions")
        ListItem(
          headlineContent = {
            Text("Media permission status", style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text =
                when (permissionStatus) {
                  MediaPermissionStatus.GRANTED -> "Audio & Video access granted"
                  MediaPermissionStatus.PARTIAL -> "Partial access — tap to grant full access"
                  MediaPermissionStatus.DENIED -> "Denied — tap to grant local media access"
                },
              style = MaterialTheme.typography.bodyMedium,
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
        SettingsDivider()
      }

      // 7. About PlayBox
      item {
        SettingsSectionHeader(title = "About PlayBox")
        ListItem(
          headlineContent = {
            Text(stringResource(R.string.settings_about_title), style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text = "PlayBox v1.0 (1) • Unified offline audio & video",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) },
          trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
          modifier =
            Modifier.clickable(onClick = onOpenAboutDialog).testTag("setting_about_row"),
        )
        ListItem(
          headlineContent = {
            Text(stringResource(R.string.settings_privacy_title), style = MaterialTheme.typography.titleSmall)
          },
          supportingContent = {
            Text(
              text = "Local-first playback • Zero user accounts",
              style = MaterialTheme.typography.bodyMedium,
            )
          },
          leadingContent = { Icon(Icons.Rounded.Policy, contentDescription = null) },
          trailingContent = { Icon(Icons.Rounded.ChevronRight, contentDescription = null) },
          colors = ListItemDefaults.colors(containerColor = Color.Transparent),
          modifier =
            Modifier.clickable(onClick = onOpenPrivacyDialog).testTag("setting_privacy_row"),
        )
        if (isPrivacyOptionsRequired && isOnline) {
          ListItem(
            headlineContent = {
              Text("Ad Privacy Options", style = MaterialTheme.typography.titleSmall)
            },
            supportingContent = {
              Text(
                text = "Manage regional ad consent choices",
                style = MaterialTheme.typography.bodyMedium,
              )
            },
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
  }
}

@Composable
private fun SettingsSectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
    modifier =
      Modifier.padding(
        start = PlayBoxDimens.ScreenHorizontalPadding,
        end = PlayBoxDimens.ScreenHorizontalPadding,
        top = 12.dp,
        bottom = 4.dp,
      ),
  )
}

@Composable
private fun SettingsDivider() {
  HorizontalDivider(
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
    modifier = Modifier.padding(horizontal = PlayBoxDimens.ScreenHorizontalPadding, vertical = 6.dp),
  )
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
    headlineContent = { Text(title, style = MaterialTheme.typography.titleSmall) },
    supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodyMedium) },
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
