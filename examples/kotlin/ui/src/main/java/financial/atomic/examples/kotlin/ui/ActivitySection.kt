package financial.atomic.examples.kotlin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** The Activity section: a timeline of what Transact reported. */
@Composable
internal fun ActivitySection(
    log: ActivityLog,
    onCopy: (String) -> Unit,
    onPick: (LogEvent) -> Unit
) {
  var newestFirst by rememberSaveable { mutableStateOf(false) }
  var filter by rememberSaveable { mutableStateOf<EventType?>(null) }
  val counts = log.events.groupingBy { it.type }.eachCount()
  val type = filter?.takeIf { it in counts }
  val shown =
      log.events
          .filter { type == null || it.type == type }
          .let { if (newestFirst) it.reversed() else it }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.weight(1f)) { SectionTitle("Activity") }
      if (log.events.isNotEmpty()) {
        ToolButton(Icons.Sort, if (newestFirst) "Show oldest first" else "Show newest first") {
          newestFirst = !newestFirst
        }
        ToolButton(Icons.Copy, "Copy the log") {
          onCopy(
              shown.joinToString("\n") {
                listOfNotNull(clock(it.time, "HH:mm:ss.SSS"), it.type.name, it.title, it.detail)
                    .joinToString("  ")
              })
        }
        ToolButton(Icons.Trash, "Clear the log") { log.clear() }
      }
    }

    if (log.events.isEmpty()) {
      Text(
          "Each callback logs here after Transact opens.",
          modifier = Modifier.fillMaxWidth().dashedBorder().padding(16.dp),
          color = Brand.Muted,
          fontSize = 14.sp,
          lineHeight = 20.sp,
      )
      return@Column
    }

    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterPill("All", log.events.size, dot = null, selected = type == null) { filter = null }
      EventType.entries
          .filter { it in counts }
          .forEach { FilterPill(it.label, counts.getValue(it), it.dot, type == it) { filter = it } }
    }
    Text(
        "Tap an event to see what its callback received.",
        color = Brand.Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      shown.forEach { event -> EventRow(event) { onPick(event) } }
    }
  }
}

@Composable
private fun ToolButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
  IconButton(onClick = onClick) {
    Icon(icon, contentDescription = label, tint = Brand.LightNavy, modifier = Modifier.size(20.dp))
  }
}

@Composable
private fun FilterPill(
    label: String,
    count: Int,
    dot: Color?,
    selected: Boolean,
    onClick: () -> Unit,
) {
  Row(
      modifier =
          Modifier.minimumInteractiveComponentSize()
              .heightIn(min = 36.dp)
              .clip(CircleShape)
              .background(if (selected) Brand.Navy else Color.White)
              .border(1.dp, if (selected) Brand.Navy else Brand.LightGreyBlue, CircleShape)
              .selectable(selected, role = Role.Tab, onClick = onClick)
              .padding(horizontal = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (dot != null) Box(Modifier.size(8.dp).background(dot, CircleShape))
    Text(
        label,
        color = if (selected) Color.White else Brand.Navy,
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
    )
    Text("$count", color = if (selected) Brand.GreyBlue else Brand.Muted, fontSize = 13.sp)
  }
}

@Composable
private fun EventRow(event: LogEvent, onClick: () -> Unit) {
  val shape = RoundedCornerShape(12.dp)
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Column(
        Modifier.width(48.dp).padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
          clock(event.time, "HH:mm") + "\n" + clock(event.time, "ss.SSS"),
          color = Brand.Muted,
          fontFamily = FontFamily.Monospace,
          fontSize = 10.sp,
          lineHeight = 14.sp,
          textAlign = TextAlign.Center,
      )
      Box(Modifier.size(10.dp).background(event.type.dot, CircleShape))
    }
    Column(
        Modifier.weight(1f)
            .clip(shape)
            .background(lerp(Color.White, event.type.dot, 0.08f))
            .border(1.dp, lerp(Color.White, event.type.dot, 0.3f), shape)
            .clickable(onClickLabel = "Show what it received", onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      TypeBadge(event.type, Modifier.padding(bottom = 4.dp))
      Text(
          event.title,
          color = Brand.Navy,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.Medium,
      )
      event.detail?.let {
        Text(
            it,
            color = Brand.Muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp,
        )
      }
    }
  }
}

@Composable
private fun TypeBadge(type: EventType, modifier: Modifier = Modifier) {
  Text(
      type.name,
      modifier =
          modifier
              .background(lerp(Color.White, type.dot, 0.16f), RoundedCornerShape(4.dp))
              .padding(horizontal = 6.dp, vertical = 2.dp),
      color = type.ink,
      fontFamily = FontFamily.Monospace,
      fontSize = 10.sp,
      lineHeight = 14.sp,
      fontWeight = FontWeight.Bold,
      letterSpacing = 0.04.em,
  )
}

/** The sheet a tapped event opens: when it came, which callback sent it, and what it received. */
@Composable
internal fun EventSheet(
    event: LogEvent,
    onCopy: (String) -> Unit,
    onCode: () -> Unit,
    onClose: () -> Unit,
) {
  Column(Modifier.padding(horizontal = 24.dp)) {
    // Outside the scroll, which would clip the button where it reaches into the drag handle.
    SheetClose(onClose)
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        TypeBadge(event.type)
        Text(
            event.title,
            modifier = Modifier.weight(1f),
            color = Brand.Navy,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Bold,
        )
      }
      Text(
          listOfNotNull(
                  clock(event.time, "MMM d, yyyy  HH:mm:ss.SSS"),
                  "callback: ${event.type.callback}",
                  event.detail)
              .joinToString("\n"),
          color = Brand.Muted,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          lineHeight = 18.sp,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "What ${event.type.callback} received",
            modifier = Modifier.weight(1f),
            color = Brand.Navy,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
        )
        if (event.data != null) TextButton(onClick = { onCopy(event.data) }) { Text("Copy") }
      }
      if (event.data != null) {
        CodeBlock(highlightData(event.data), fontSize = 12.sp, wrap = true)
      } else {
        Text("Nothing. This callback takes no arguments.", color = Brand.Muted, fontSize = 14.sp)
      }
      Row(
          Modifier.fillMaxWidth()
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Brand.LavenderLight)
              .border(1.dp, Color(0xFFD4CBFB), RoundedCornerShape(12.dp))
              .clickable(role = Role.Button, onClick = onCode)
              .padding(horizontal = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(Icons.Code, null, tint = Brand.VioletDeep, modifier = Modifier.size(20.dp))
        Text(
            "See the code that logged this",
            modifier = Modifier.weight(1f),
            color = Brand.VioletDeep,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Icon(Icons.ChevronRight, null, tint = Brand.VioletDeep, modifier = Modifier.size(18.dp))
      }
    }
  }
}

private fun Modifier.dashedBorder() = drawBehind {
  val dash = 4.dp.toPx()
  drawRoundRect(
      Brand.DarkGreyBlue,
      cornerRadius = CornerRadius(12.dp.toPx()),
      style =
          Stroke(
              width = 1.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
          ),
  )
}
