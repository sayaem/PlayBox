package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.permissions.MediaPermissionStatus
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled

@Composable
fun SectionHeader(
  title: String,
  count: Int? = null,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (count != null && count > 0) {
        Text(
          text = count.toString(),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    if (actionLabel != null && onActionClick != null) {
      TextButton(
        onClick = onActionClick,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
fun PlayBoxCategoryTabs(
  tabs: List<String>,
  selectedIndex: Int,
  onTabSelected: (Int) -> Unit,
  tagPrefix: String,
  modifier: Modifier = Modifier,
) {
  val reducedMotion = rememberReducedMotionEnabled()

  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    tabs.forEachIndexed { index, title ->
      val selected = index == selectedIndex
      val containerColor by
        animateColorAsState(
          targetValue =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow,
          animationSpec = PlayBoxMotion.quickTween(reducedMotion),
          label = "tab_bg",
        )
      val textColor by
        animateColorAsState(
          targetValue =
            if (selected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant,
          animationSpec = PlayBoxMotion.quickTween(reducedMotion),
          label = "tab_fg",
        )
      val borderModifier =
        Modifier.border(
          BorderStroke(
            width = if (selected) 1.dp else 0.75.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
              else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
          ),
          shape = CircleShape,
        )

      Box(
        modifier =
          Modifier
            .height(32.dp)
            .clip(CircleShape)
            .background(containerColor)
            .then(borderModifier)
            .clickable { onTabSelected(index) }
            .padding(horizontal = 14.dp)
            .testTag("${tagPrefix}_tab_$index"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          color = textColor,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun PlayBoxPermissionBanner(
  permissionStatus: MediaPermissionStatus,
  onRequestPermissions: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (permissionStatus == MediaPermissionStatus.GRANTED) return

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .background(MaterialTheme.colorScheme.surfaceContainerLow)
        .border(
          width = 0.75.dp,
          color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f),
          shape = MaterialTheme.shapes.medium,
        )
        .padding(horizontal = 12.dp, vertical = 10.dp)
        .testTag("permission_banner_card"),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
      shape = CircleShape,
      modifier = Modifier.size(34.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.FolderOpen,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = stringResource(R.string.permission_needed_title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text =
          if (permissionStatus == MediaPermissionStatus.PARTIAL) {
            stringResource(R.string.permission_partial_body)
          } else {
            stringResource(R.string.permission_needed_body)
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
    Button(
      onClick = onRequestPermissions,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
      modifier =
        Modifier.minimumInteractiveComponentSize().testTag("grant_media_permission_button"),
    ) {
      Text(
        text = stringResource(R.string.permission_grant_cta),
        style = MaterialTheme.typography.labelLarge,
      )
    }
  }
}

@Composable
fun PlayBoxEmptyState(
  title: String,
  message: String,
  icon: ImageVector = Icons.Rounded.Movie,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  testTag: String = "empty_state_card",
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp, vertical = 14.dp)
        .testTag(testTag),
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceContainer,
      shape = CircleShape,
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (actionLabel != null && onAction != null) {
      OutlinedButton(
        onClick = onAction,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(actionLabel, style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}

@Composable
fun PlayBoxLoadingPlaceholder(
  itemCount: Int = 4,
  modifier: Modifier = Modifier,
) {
  val reducedMotion = rememberReducedMotionEnabled()
  val alpha =
    if (reducedMotion) {
      0.5f
    } else {
      val transition = rememberInfiniteTransition(label = "loading_pulse")
      val animated by
        transition.animateFloat(
          initialValue = 0.35f,
          targetValue = 0.7f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 800),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "pulse_alpha",
        )
      animated
    }

  Column(
    modifier = modifier.fillMaxWidth().testTag("loading_placeholder"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    repeat(itemCount) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(width = 116.dp, height = 66.dp)
              .clip(MaterialTheme.shapes.small)
              .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha))
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.7f)
                .height(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha))
          )
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.45f)
                .height(9.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha))
          )
        }
      }
    }
  }
}

@Composable
fun PlayBoxErrorCard(
  message: String,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
    modifier = modifier.fillMaxWidth().testTag("error_state_card"),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.ErrorOutline,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.error,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier.weight(1f),
      )
      TextButton(onClick = onRetry, modifier = Modifier.minimumInteractiveComponentSize()) {
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Retry", style = MaterialTheme.typography.labelLarge)
      }
    }
  }
}
