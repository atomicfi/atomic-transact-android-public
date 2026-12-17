package financial.atomic.examples.kotlin.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Atomic's marketing palette, from the Atomic Design System. */
object Brand {
  val Navy = Color(0xFF120D40)
  val LightNavy = Color(0xFF292172)
  val Ink = Color(0xFF0C0C1A)
  val Violet = Color(0xFF6D4DF5)
  val VioletDeep = Color(0xFF4B2FC9)
  val VioletOnDark = Color(0xFF7D89FF)
  val DarkGreyBlue = Color(0xFF8E95C6)
  val GreyBlue = Color(0xFFAEB2D6)
  val LightGreyBlue = Color(0xFFD9DBEE)
  val Lavender = Color(0xFFEDEBFA)
  val LavenderLight = Color(0xFFF6F5FD)
  val Muted = Color(0xFF555A7C)
  val Warning = Color(0xFFB25E09)
  val Danger = Color(0xFFC2324A)
  val Success = Color(0xFF1E7F4F)

  /** Atomic's brand gradient, for badges. */
  val Gradient = Brush.linearGradient(listOf(Color(0xFF6435C5), Color(0xFF915CFD)))

  /** The light page background. */
  val Wash = Brush.linearGradient(listOf(Lavender, Color(0xFFE3E7F6), Color(0xFFEFE6F7)))

  /** Headline text on the dark header. */
  val HeadlineGradient = Brush.verticalGradient(listOf(Color(0xFFF9FEFF), Color(0xFF9FA3B8)))

  /** The one accent word in a headline on the dark header. */
  val VioletGradient =
      Brush.horizontalGradient(listOf(VioletOnDark, VioletOnDark.copy(alpha = 0.5f)))
}

@Composable
fun BrandTheme(content: @Composable () -> Unit) {
  MaterialTheme(
      colorScheme =
          lightColorScheme(
              primary = Brand.Violet,
              onPrimary = Color.White,
              secondary = Brand.Navy,
              onSecondary = Color.White,
              background = Brand.Lavender,
              onBackground = Brand.Navy,
              surface = Color.White,
              onSurface = Brand.Navy,
              surfaceVariant = Brand.LavenderLight,
              onSurfaceVariant = Brand.Muted,
              surfaceContainer = Color.White,
              surfaceContainerHigh = Color.White,
              outline = Brand.LightGreyBlue,
              outlineVariant = Brand.Lavender,
              error = Brand.Danger,
          ),
      content = content,
  )
}
