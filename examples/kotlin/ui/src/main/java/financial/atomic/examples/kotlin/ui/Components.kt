package financial.atomic.examples.kotlin.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** The dark header at the top of each screen: ink, a soft violet glow and a dotted grid. */
@Composable
fun HeroHeader(
    top: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
  val onExamples = LocalOnExamples.current
  Column(
      modifier =
          Modifier.fillMaxWidth()
              .drawBehind {
                drawRect(Brand.Ink)
                val step = 36.dp.toPx()
                val dot = Brand.LightGreyBlue.copy(alpha = 0.12f)
                var y = step / 2
                while (y < size.height) {
                  var x = step / 2
                  while (x < size.width) {
                    drawCircle(dot, radius = 1.dp.toPx(), center = Offset(x, y))
                    x += step
                  }
                  y += step
                }
                drawRect(
                    Brush.radialGradient(
                        listOf(Brand.Violet.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(size.width / 2, 0f),
                        radius = size.width * 0.7f,
                    ))
              }
              .statusBarsPadding()
              .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (top != null || onExamples != null) {
      Row(
          modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          top?.invoke(this)
        }
        onExamples?.let { ExamplesButton(it) }
      }
    }
    content()
  }
}

/**
 * Goes back to the examples app's list. Each example's activity sets it; your app won't need it.
 */
val LocalOnExamples = staticCompositionLocalOf<(() -> Unit)?> { null }

@Composable
private fun ExamplesButton(onClick: () -> Unit) = HeaderButton(Icons.Grid, "Examples", onClick)

/** A pill button on the dark header, such as Examples or a way back. */
@Composable
fun HeaderButton(icon: ImageVector, label: String, onClick: () -> Unit) {
  Row(
      modifier =
          Modifier.heightIn(min = 44.dp)
              .clip(CircleShape)
              .background(Brand.LightGreyBlue.copy(alpha = 0.14f))
              .clickable(role = Role.Button, onClick = onClick)
              .padding(start = 12.dp, end = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
  }
}

/**
 * Fills the status bar with the header's ink once the screen scrolls, so its icons stay readable.
 */
@Composable
fun BoxScope.StatusBarScrim(visible: Boolean) {
  val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "StatusBarScrim")
  Box(
      Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .windowInsetsTopHeight(WindowInsets.statusBars)
          .graphicsLayer { this.alpha = alpha }
          .background(Brand.Ink))
}

/** A headline in the header's gradient. [accent] is a last word in violet, as in "Payments Hub". */
@Composable
fun HeroTitle(text: String, accent: String? = null, size: TextUnit = 40.sp) {
  Text(
      buildAnnotatedString {
        withStyle(SpanStyle(brush = Brand.HeadlineGradient)) { append(text) }
        if (accent != null) {
          append(" ")
          withStyle(SpanStyle(brush = Brand.VioletGradient)) { append(accent) }
        }
      },
      fontSize = size,
      lineHeight = size * 1.15f,
      fontWeight = FontWeight.Black,
      letterSpacing = (-0.01).em,
  )
}

/** A small mono label, in capitals. */
@Composable
fun Eyebrow(text: String, color: Color = Brand.Muted, modifier: Modifier = Modifier) {
  Text(
      text.uppercase(),
      modifier = modifier,
      color = color,
      fontFamily = FontFamily.Monospace,
      fontSize = 11.sp,
      lineHeight = 16.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.18.em,
  )
}

@Composable
fun BackLink(label: String, onClick: () -> Unit) {
  Row(
      modifier = Modifier.clickable(onClick = onClick).padding(vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
        Icons.ChevronLeft,
        contentDescription = null,
        tint = Brand.VioletOnDark,
        modifier = Modifier.size(18.dp))
    Text(label, color = Brand.VioletOnDark, fontSize = 15.sp, fontWeight = FontWeight.Medium)
  }
}

@Composable
fun SectionTitle(text: String) {
  Text(text, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold, color = Brand.Navy)
}

/** A white card with a hairline border, for lists and grouped details. */
@Composable
fun BrandCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
  Surface(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = Color.White,
      border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.06f)),
      shadowElevation = 1.dp,
  ) {
    Column(content = content)
  }
}

/** Puts a hairline between the rows of a [BrandCard]. */
@Composable
fun <T> CardRows(items: List<T>, row: @Composable (T) -> Unit) {
  items.forEachIndexed { index, item ->
    if (index > 0) HorizontalDivider(color = Brand.Lavender)
    row(item)
  }
}

/** A tinted box for tips and notices. */
@Composable
fun Note(text: String) {
  Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = Brand.LavenderLight,
      border = BorderStroke(1.dp, Brand.LightGreyBlue),
  ) {
    Text(
        text,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        color = Brand.Navy,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
  }
}

/** Line icons drawn here, so the app needs no icon library. */
/** A row that opens another screen, with an icon, a title, a line about it and a chevron. */
@Composable
fun LinkRow(icon: ImageVector, title: String, description: String, onClick: () -> Unit) {
  Row(
      modifier =
          Modifier.fillMaxWidth()
              .clickable(role = Role.Button, onClick = onClick)
              .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Box(
        Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Brand.Gradient),
        contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(
          title,
          color = Brand.Navy,
          fontSize = 15.sp,
          lineHeight = 22.sp,
          fontWeight = FontWeight.Bold)
      Text(description, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
    }
    Icon(
        Icons.ChevronRight,
        contentDescription = null,
        tint = Brand.DarkGreyBlue,
        modifier = Modifier.size(20.dp),
    )
  }
}

/** Pill-shaped tabs, for a choice of two to four. */
@Composable
fun PillTabs(
    labels: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit,
) {
  Row(
      modifier.fillMaxWidth().background(Brand.Lavender, CircleShape).padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    labels.forEachIndexed { index, label ->
      val on = index == selected
      Box(
          Modifier.weight(1f)
              .heightIn(min = 40.dp)
              .clip(CircleShape)
              .background(if (on) Color.White else Color.Transparent)
              .selectable(on, role = Role.Tab) { onSelect(index) },
          contentAlignment = Alignment.Center,
      ) {
        Text(
            label,
            color = if (on) Brand.Navy else Brand.Muted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
      }
    }
  }
}

object Icons {
  val ChevronLeft =
      line("ChevronLeft") {
        moveTo(15f, 6f)
        lineTo(9f, 12f)
        lineTo(15f, 18f)
      }
  val ChevronRight =
      line("ChevronRight") {
        moveTo(9f, 6f)
        lineTo(15f, 12f)
        lineTo(9f, 18f)
      }
  val Grid =
      line("Grid") {
        for (x in listOf(4f, 14f)) for (y in listOf(4f, 14f)) roundRect(x, y, 6f, 1.5f)
      }
  val Plus =
      line("Plus") {
        moveTo(12f, 5f)
        verticalLineTo(19f)
        moveTo(5f, 12f)
        horizontalLineTo(19f)
      }
  val Close =
      line("Close") {
        moveTo(6f, 6f)
        lineTo(18f, 18f)
        moveTo(18f, 6f)
        lineTo(6f, 18f)
      }
  val Pencil =
      line("Pencil") {
        moveTo(4f, 20f)
        horizontalLineTo(8f)
        lineTo(19f, 9f)
        lineTo(15f, 5f)
        lineTo(4f, 16f)
        close()
        moveTo(13f, 7f)
        lineTo(17f, 11f)
      }
  val Card =
      line("Card") {
        moveTo(5f, 6f)
        horizontalLineTo(19f)
        arcTo(2f, 2f, 0f, false, true, 21f, 8f)
        verticalLineTo(16f)
        arcTo(2f, 2f, 0f, false, true, 19f, 18f)
        horizontalLineTo(5f)
        arcTo(2f, 2f, 0f, false, true, 3f, 16f)
        verticalLineTo(8f)
        arcTo(2f, 2f, 0f, false, true, 5f, 6f)
        close()
        moveTo(3f, 10f)
        horizontalLineTo(21f)
        moveTo(7f, 15f)
        horizontalLineTo(10f)
      }
  val Search =
      line("Search") {
        moveTo(18f, 11f)
        arcTo(7f, 7f, 0f, true, true, 4f, 11f)
        arcTo(7f, 7f, 0f, true, true, 18f, 11f)
        close()
        moveTo(16f, 16f)
        lineTo(20f, 20f)
      }
  val Check =
      line("Check") {
        moveTo(5f, 12.5f)
        lineTo(10f, 17.5f)
        lineTo(19f, 7f)
      }
  val Key =
      line("Key") {
        moveTo(3f, 15f)
        arcTo(5f, 5f, 0f, true, true, 13f, 15f)
        arcTo(5f, 5f, 0f, true, true, 3f, 15f)
        close()
        moveTo(11.5f, 11.5f)
        lineTo(21f, 2f)
        moveTo(15f, 8f)
        lineTo(17.5f, 10.5f)
        moveTo(18f, 5f)
        lineTo(20.5f, 7.5f)
      }
  val Code =
      line("Code") {
        moveTo(9f, 7f)
        lineTo(4f, 12f)
        lineTo(9f, 17f)
        moveTo(15f, 7f)
        lineTo(20f, 12f)
        lineTo(15f, 17f)
      }
  val Copy =
      line("Copy") {
        roundRect(9f, 9f, 11f, 2f)
        moveTo(5f, 15f)
        verticalLineTo(6f)
        arcTo(2f, 2f, 0f, false, true, 7f, 4f)
        horizontalLineTo(16f)
      }
  val Trash =
      line("Trash") {
        moveTo(4f, 7f)
        horizontalLineTo(20f)
        moveTo(10f, 11f)
        verticalLineTo(17f)
        moveTo(14f, 11f)
        verticalLineTo(17f)
        moveTo(6f, 7f)
        lineTo(7f, 19f)
        arcTo(2f, 2f, 0f, false, false, 9f, 21f)
        horizontalLineTo(15f)
        arcTo(2f, 2f, 0f, false, false, 17f, 19f)
        lineTo(18f, 7f)
        moveTo(9f, 7f)
        verticalLineTo(4f)
        horizontalLineTo(15f)
        verticalLineTo(7f)
      }
  val Sort =
      line("Sort") {
        moveTo(7f, 20f)
        verticalLineTo(4f)
        moveTo(3f, 8f)
        lineTo(7f, 4f)
        lineTo(11f, 8f)
        moveTo(17f, 4f)
        verticalLineTo(20f)
        moveTo(13f, 16f)
        lineTo(17f, 20f)
        lineTo(21f, 16f)
      }
  val Pause =
      filled("Pause") {
        moveTo(7f, 5f)
        horizontalLineTo(10.5f)
        verticalLineTo(19f)
        horizontalLineTo(7f)
        close()
        moveTo(13.5f, 5f)
        horizontalLineTo(17f)
        verticalLineTo(19f)
        horizontalLineTo(13.5f)
        close()
      }
  val MoreVertical =
      filled("MoreVertical") {
        for (y in listOf(5f, 12f, 19f)) {
          moveTo(14f, y)
          arcTo(2f, 2f, 0f, true, true, 10f, y)
          arcTo(2f, 2f, 0f, true, true, 14f, y)
          close()
        }
      }

  private fun PathBuilder.roundRect(x: Float, y: Float, side: Float, r: Float) {
    moveTo(x + r, y)
    horizontalLineTo(x + side - r)
    arcTo(r, r, 0f, false, true, x + side, y + r)
    verticalLineTo(y + side - r)
    arcTo(r, r, 0f, false, true, x + side - r, y + side)
    horizontalLineTo(x + r)
    arcTo(r, r, 0f, false, true, x, y + side - r)
    verticalLineTo(y + r)
    arcTo(r, r, 0f, false, true, x + r, y)
    close()
  }

  private fun line(name: String, block: PathBuilder.() -> Unit): ImageVector =
      ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
          .path(
              stroke = SolidColor(Color.Black),
              strokeLineWidth = 2f,
              strokeLineCap = StrokeCap.Round,
              strokeLineJoin = StrokeJoin.Round,
              pathBuilder = block,
          )
          .build()

  private fun filled(name: String, block: PathBuilder.() -> Unit): ImageVector =
      ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
          .path(fill = SolidColor(Color.Black), pathBuilder = block)
          .build()
}
