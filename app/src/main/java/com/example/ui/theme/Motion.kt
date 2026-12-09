package com.example.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
fun rememberReducedMotionEnabled(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    runCatching {
      Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
      ) == 0f
    }.getOrDefault(false)
  }
}

object PlayBoxMotion {
  const val TRANSITION_DURATION_MS = 240

  fun <T> snappySpring(): FiniteAnimationSpec<T> =
    spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    )

  fun <T> quickTween(reducedMotion: Boolean): FiniteAnimationSpec<T> =
    tween(durationMillis = if (reducedMotion) 0 else TRANSITION_DURATION_MS)
}
