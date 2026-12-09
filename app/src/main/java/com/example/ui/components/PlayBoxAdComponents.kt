package com.example.ui.components

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Renders a native ad styled seamlessly to PlayBox's Material 3 surface tokens.
 * Completely collapses (zero height/margin) when offline, during active playback, or when unloaded.
 */
@Composable
fun PlayBoxNativeAdCard(
  nativeAd: NativeAd?,
  isOnline: Boolean,
  isMediaPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  if (!isOnline || isMediaPlaying || nativeAd == null) {
    return
  }

  val surfaceColor = MaterialTheme.colorScheme.surfaceContainerLow.toArgb()
  val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
  val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
  val primaryColor = MaterialTheme.colorScheme.primary.toArgb()
  val onPrimaryColor = MaterialTheme.colorScheme.onPrimary.toArgb()
  val badgeBgColor = MaterialTheme.colorScheme.secondaryContainer.toArgb()
  val badgeTextColor = MaterialTheme.colorScheme.onSecondaryContainer.toArgb()

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape = MaterialTheme.shapes.medium,
    border =
      BorderStroke(
        width = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
      ),
    modifier =
      modifier
        .fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .testTag("playbox_native_ad_card"),
  ) {
    AndroidView(
      factory = { context -> createNativeAdView(context) },
      update = { adView ->
        bindNativeAdView(
          adView = adView,
          nativeAd = nativeAd,
          surfaceColor = surfaceColor,
          titleColor = titleColor,
          bodyColor = bodyColor,
          primaryColor = primaryColor,
          onPrimaryColor = onPrimaryColor,
          badgeBgColor = badgeBgColor,
          badgeTextColor = badgeTextColor,
        )
      },
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

private fun createNativeAdView(context: Context): NativeAdView {
  val dp = { value: Int ->
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value.toFloat(),
      context.resources.displayMetrics,
    ).toInt()
  }

  val root = LinearLayout(context).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(14), dp(12), dp(14), dp(12))
    layoutParams =
      ViewGroup.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
      )
  }

  val topRow = LinearLayout(context).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    layoutParams =
      LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
  }

  val iconView = ImageView(context).apply {
    id = View.generateViewId()
    scaleType = ImageView.ScaleType.CENTER_CROP
    layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginEnd = dp(12) }
  }

  val textCol = LinearLayout(context).apply {
    orientation = LinearLayout.VERTICAL
    layoutParams =
      LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
  }

  val badgeRow = LinearLayout(context).apply {
    orientation = LinearLayout.HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
  }

  val manropeRegular = ResourcesCompat.getFont(context, R.font.manrope)
  val manropeBold =
    manropeRegular?.let { Typeface.create(it, Typeface.BOLD) } ?: Typeface.DEFAULT_BOLD

  val adBadge = TextView(context).apply {
    tag = "ad_badge"
    text = "Ad"
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
    typeface = manropeRegular ?: Typeface.DEFAULT
    setPadding(dp(6), dp(1), dp(6), dp(1))
  }

  val advertiserView = TextView(context).apply {
    tag = "ad_advertiser"
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
    typeface = manropeRegular ?: Typeface.DEFAULT
    maxLines = 1
    ellipsize = TextUtils.TruncateAt.END
    setPadding(dp(6), 0, 0, 0)
  }

  badgeRow.addView(adBadge)
  badgeRow.addView(advertiserView)

  val headlineView = TextView(context).apply {
    tag = "ad_headline"
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
    typeface = manropeBold
    maxLines = 1
    ellipsize = TextUtils.TruncateAt.END
  }

  val bodyView = TextView(context).apply {
    tag = "ad_body"
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
    typeface = manropeRegular ?: Typeface.DEFAULT
    maxLines = 2
    ellipsize = TextUtils.TruncateAt.END
  }

  textCol.addView(badgeRow)
  textCol.addView(headlineView)
  textCol.addView(bodyView)

  val ctaButton = Button(context).apply {
    tag = "ad_cta"
    isAllCaps = false
    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
    typeface = manropeRegular ?: Typeface.DEFAULT
    minHeight = dp(38)
    setPadding(dp(14), dp(4), dp(14), dp(4))
    layoutParams =
      LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      ).apply { marginStart = dp(10) }
  }

  topRow.addView(iconView)
  topRow.addView(textCol)
  topRow.addView(ctaButton)
  root.addView(topRow)

  return NativeAdView(context).apply {
    addView(root)
    this.iconView = iconView
    this.headlineView = headlineView
    this.bodyView = bodyView
    this.advertiserView = advertiserView
    this.callToActionView = ctaButton
  }
}

private fun bindNativeAdView(
  adView: NativeAdView,
  nativeAd: NativeAd,
  surfaceColor: Int,
  titleColor: Int,
  bodyColor: Int,
  primaryColor: Int,
  onPrimaryColor: Int,
  badgeBgColor: Int,
  badgeTextColor: Int,
) {
  val dp = { value: Float ->
    TypedValue.applyDimension(
      TypedValue.COMPLEX_UNIT_DIP,
      value,
      adView.resources.displayMetrics,
    )
  }

  adView.setBackgroundColor(surfaceColor)

  val badge = adView.findViewWithTag<TextView>("ad_badge")
  badge?.apply {
    setTextColor(badgeTextColor)
    background = GradientDrawable().apply {
      setColor(badgeBgColor)
      cornerRadius = dp(6f)
    }
  }

  val headline = adView.headlineView as? TextView
  headline?.apply {
    text = nativeAd.headline.orEmpty()
    setTextColor(titleColor)
  }

  val body = adView.bodyView as? TextView
  body?.apply {
    val textContent = nativeAd.body
    if (textContent.isNullOrBlank()) {
      visibility = View.GONE
    } else {
      visibility = View.VISIBLE
      text = textContent
      setTextColor(bodyColor)
    }
  }

  val advertiser = adView.advertiserView as? TextView
  advertiser?.apply {
    val sponsor = nativeAd.advertiser
    if (sponsor.isNullOrBlank()) {
      visibility = View.GONE
    } else {
      visibility = View.VISIBLE
      text = sponsor
      setTextColor(bodyColor)
    }
  }

  val icon = adView.iconView as? ImageView
  icon?.apply {
    val drawable = nativeAd.icon?.drawable
    if (drawable == null) {
      visibility = View.GONE
    } else {
      visibility = View.VISIBLE
      setImageDrawable(drawable)
    }
  }

  val cta = adView.callToActionView as? Button
  cta?.apply {
    val label = nativeAd.callToAction
    if (label.isNullOrBlank()) {
      visibility = View.GONE
    } else {
      visibility = View.VISIBLE
      text = label
      setTextColor(onPrimaryColor)
      background = GradientDrawable().apply {
        setColor(primaryColor)
        cornerRadius = dp(20f)
      }
    }
  }

  adView.setNativeAd(nativeAd)
}
