package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.permissions.MediaPermissionStatus
import com.example.ui.theme.PlayBoxDimens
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
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (count != null && count > 0) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          shape = CircleShape,
        ) {
          Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
    }

    if (actionLabel != null && onActionClick != null) {
      TextButton(
        onClick = onActionClick,
        modifier = Modifier.minimumInteractiveComponentSize(),
      ) {
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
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
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceContainerHigh,
          animationSpec = PlayBoxMotion.quickTween(reducedMotion),
          label = "tab_bg",
        )
      val textColor by
        animateColorAsState(
          targetValue =
            if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
          animationSpec = PlayBoxMotion.quickTween(reducedMotion),
          label = "tab_fg",
        )

      Box(
        modifier =
          Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(containerColor)
            .clickable { onTabSelected(index) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("${tagPrefix}_tab_$index"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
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

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    shape = MaterialTheme.shapes.large,
    modifier =
      modifier
        .fillMaxWidth()
        .border(
          width = 1.dp,
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
          shape = MaterialTheme.shapes.large,
        )
        .testTag("permission_banner_card"),
  ) {
    Row(
      modifier = Modifier.padding(PlayBoxDimens.SpaceMd),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
        shape = CircleShape,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.Shield,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stringResource(R.string.permission_needed_title),
          style = MaterialTheme.typography.titleMedium,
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
        )
      }
      Button(
        onClick = onRequestPermissions,
        modifier =
          Modifier.minimumInteractiveComponentSize().testTag("grant_media_permission_button"),
      ) {
        Text(text = stringResource(R.string.permission_grant_cta))
      }
    }
  }
}

@Composable
fun PlayBoxEmptyState(
  title: String,
  message: String,
  showIllustration: Boolean = true,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  testTag: String = "empty_state_card",
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth().testTag(testTag),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(PlayBoxDimens.SpaceLg),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (showIllustration) {
        Image(
          painter = painterResource(id = R.drawable.img_empty_media_1796806424067),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(width = 160.dp, height = 112.dp).clip(MaterialTheme.shapes.medium),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        OutlinedButton(
          onClick = onAction,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(actionLabel)
        }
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
          targetValue = 0.75f,
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 850),
              repeatMode = RepeatMode.Reverse,
            ),
          label = "pulse_alpha",
        )
      animated
    }

  Column(
    modifier = modifier.fillMaxWidth().testTag("loading_placeholder"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    repeat(itemCount) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = alpha))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(48.dp)
              .clip(MaterialTheme.shapes.small)
              .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha))
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.65f)
                .height(14.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha))
          )
          Box(
            modifier =
              Modifier
                .fillMaxWidth(0.4f)
                .height(10.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = alpha))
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
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("error_state_card"),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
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
        Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(4.dp))
        Text("Retry")
      }
    }
  }
}
