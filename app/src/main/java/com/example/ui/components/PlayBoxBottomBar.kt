package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PlayBoxDimens
import com.example.ui.theme.PlayBoxMotion
import com.example.ui.theme.rememberReducedMotionEnabled

data class PlayBoxNavItem(
  val route: Any,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun PlayBoxBottomBar(
  items: List<PlayBoxNavItem>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val reducedMotion = rememberReducedMotionEnabled()

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    modifier = modifier.fillMaxWidth().testTag("bottom_navigation_bar"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(
        thickness = 0.75.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f),
      )
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .height(PlayBoxDimens.BottomBarHeight)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items.forEachIndexed { index, item ->
          val selected = index == selectedIndex
          val interactionSource = remember { MutableInteractionSource() }

          val contentColor by
            animateColorAsState(
              targetValue =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              animationSpec = PlayBoxMotion.quickTween(reducedMotion),
              label = "nav_color",
            )
          val indicatorWidth by
            animateDpAsState(
              targetValue = if (selected) 24.dp else 0.dp,
              animationSpec = PlayBoxMotion.snappySpring(),
              label = "nav_indicator_width",
            )
          val iconScale by
            animateFloatAsState(
              targetValue = if (selected && !reducedMotion) 1.08f else 1f,
              animationSpec = PlayBoxMotion.snappySpring(),
              label = "nav_icon_scale",
            )

          Column(
            modifier =
              Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .clickable(
                  interactionSource = interactionSource,
                  indication = null,
                  role = Role.Tab,
                  onClick = { onSelect(index) },
                )
                .padding(bottom = 2.dp)
                .testTag(item.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier = Modifier.height(3.dp),
              contentAlignment = Alignment.Center,
            ) {
              if (indicatorWidth > 2.dp) {
                Box(
                  modifier =
                    Modifier
                      .width(indicatorWidth)
                      .height(2.5.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary)
                )
              }
            }
            Spacer(modifier = Modifier.height(5.dp))
            Icon(
              imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
              contentDescription = item.label,
              tint = contentColor,
              modifier = Modifier.size(22.dp).scale(iconScale),
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall,
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}
