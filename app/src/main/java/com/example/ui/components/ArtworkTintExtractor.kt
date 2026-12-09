package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.ui.theme.rememberReducedMotionEnabled
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun rememberArtworkAmbientColor(
  artworkUri: String?,
  fallbackColor: Color,
): State<Color> {
  val context = LocalContext.current
  val reducedMotion = rememberReducedMotionEnabled()
  var targetColor by remember(fallbackColor) { mutableStateOf(fallbackColor) }

  LaunchedEffect(artworkUri, fallbackColor) {
    if (artworkUri.isNullOrBlank()) {
      targetColor = fallbackColor
      return@LaunchedEffect
    }
    val sampled =
      withContext(Dispatchers.IO) {
        runCatching {
          val request =
            ImageRequest.Builder(context)
              .data(artworkUri)
              .size(48)
              .allowHardware(false)
              .build()
          val result = context.imageLoader.execute(request) as? SuccessResult ?: return@runCatching null
          val drawable = result.drawable
          val bitmap =
            if (drawable is BitmapDrawable) {
              drawable.bitmap
            } else {
              val w = drawable.intrinsicWidth.coerceIn(16, 48)
              val h = drawable.intrinsicHeight.coerceIn(16, 48)
              val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
              val canvas = Canvas(bmp)
              drawable.setBounds(0, 0, w, h)
              drawable.draw(canvas)
              bmp
            }
          extractAmbientTint(bitmap)
        }.getOrNull()
      }
    targetColor = sampled ?: fallbackColor
  }

  return animateColorAsState(
    targetValue = targetColor,
    animationSpec = tween(durationMillis = if (reducedMotion) 0 else 420),
    label = "artwork_ambient_tint",
  )
}

private fun extractAmbientTint(bitmap: Bitmap): Color? {
  val width = bitmap.width
  val height = bitmap.height
  if (width <= 0 || height <= 0) return null

  val stepX = (width / 16).coerceAtLeast(1)
  val stepY = (height / 16).coerceAtLeast(1)
  val hsv = FloatArray(3)
  var weightedR = 0f
  var weightedG = 0f
  var weightedB = 0f
  var totalWeight = 0f

  var y = 0
  while (y < height) {
    var x = 0
    while (x < width) {
      val pixel = bitmap.getPixel(x, y)
      if (AndroidColor.alpha(pixel) >= 128) {
        AndroidColor.colorToHSV(pixel, hsv)
        val saturation = hsv[1]
        val value = hsv[2]
        if (value in 0.14f..0.90f && saturation >= 0.15f) {
          val weight = saturation * 0.75f + 0.25f
          weightedR += AndroidColor.red(pixel) * weight
          weightedG += AndroidColor.green(pixel) * weight
          weightedB += AndroidColor.blue(pixel) * weight
          totalWeight += weight
        }
      }
      x += stepX
    }
    y += stepY
  }

  if (totalWeight <= 0.01f) return null

  val avgColor =
    AndroidColor.rgb(
      (weightedR / totalWeight).toInt().coerceIn(0, 255),
      (weightedG / totalWeight).toInt().coerceIn(0, 255),
      (weightedB / totalWeight).toInt().coerceIn(0, 255),
    )
  AndroidColor.colorToHSV(avgColor, hsv)
  // Keep ambient tint rich and cinema-safe so ivory typography stays crisp
  hsv[1] = hsv[1].coerceIn(0.32f, 0.72f)
  hsv[2] = hsv[2].coerceIn(0.48f, 0.80f)
  return Color(AndroidColor.HSVToColor(hsv))
}
