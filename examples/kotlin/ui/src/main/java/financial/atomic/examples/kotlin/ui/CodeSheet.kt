package financial.atomic.examples.kotlin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shows the code that the [action] button runs, read from the example's source. Each callback's
 * step says when it last ran, and [highlight] marks the callback of the event that opened the
 * sheet.
 *
 * @param code The class to show. The example's build copies its sources into assets.
 * @param module The example's folder under `examples`, for its link to GitHub.
 */
@Composable
internal fun CodeSheet(
    product: String,
    action: String,
    code: Class<*>,
    module: String,
    log: ActivityLog,
    highlight: String?,
    onCopy: (String) -> Unit,
    onClose: () -> Unit,
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  val path = code.name.replace('.', '/') + ".kt"
  val file = code.simpleName + ".kt"
  val source =
      remember(code) {
        runCatching { context.assets.open(path).bufferedReader().use { it.readText() } }.getOrNull()
      }
  val steps = remember(source) { source?.let(::codeSteps).orEmpty() }
  var tab by remember { mutableIntStateOf(0) }
  val list = rememberLazyListState()
  val picked = steps.indexOfFirst { it.key == highlight }
  // The caption comes first.
  LaunchedEffect(picked) { if (picked >= 0) list.animateScrollToItem(picked + 1) }

  Column(Modifier.fillMaxHeight()) {
    Column(
        Modifier.padding(horizontal = 24.dp).padding(bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column {
        SheetClose(onClose)
        Eyebrow("$product · TransactSession", color = Brand.Violet)
        Text(
            "What $action runs",
            modifier = Modifier.padding(top = 2.dp),
            color = Brand.Navy,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Bold,
        )
      }
      PillTabs(listOf("Steps", file), tab) { tab = it }
    }

    LazyColumn(
        Modifier.weight(1f),
        state = list,
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      when {
        source == null -> item { Caption("This build doesn't include $file.") }
        tab == 0 -> {
          item {
            Caption(
                if (picked >= 0)
                    "The step that logged the event you picked is highlighted. The others show " +
                        "when they last ran."
                else "$action runs this code. Each step shows when it last ran.")
          }
          itemsIndexed(steps) { index, step ->
            StepCard(index + 1, step, stepStatus(step, log, action), picked = index == picked)
          }
        }
        else -> {
          item { Caption("The whole view model, with what it imports.") }
          item { NumberedCode(source) }
        }
      }
    }

    Row(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Button(
          onClick = { source?.let(onCopy) },
          enabled = source != null,
          modifier = Modifier.weight(1f).height(48.dp),
      ) {
        Text("Copy code", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
      }
      OutlinedButton(
          onClick = { uriHandler.openUri("$GitHub/$module/src/main/java/$path") },
          modifier = Modifier.weight(1f).height(48.dp),
      ) {
        Text("View on GitHub", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

/** Where each release publishes the examples. */
private const val GitHub =
    "https://github.com/atomicfi/atomic-transact-android-public/blob/main/examples"

/** A sheet's close button, on its own row above the header, at the right. */
@Composable
fun SheetClose(onClose: () -> Unit) {
  Box(
      // Pulls the button up into the drag handle's padding, leaving a few dp under the handle.
      Modifier.fillMaxWidth().layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val pull = 36.dp.roundToPx()
        layout(placeable.width, placeable.height - pull) { placeable.place(0, -pull) }
      },
      contentAlignment = Alignment.CenterEnd,
  ) {
    // Lines the icon up with the header's right edge.
    IconButton(onClick = onClose, modifier = Modifier.offset(x = 10.dp)) {
      Icon(Icons.Close, "Close", tint = Brand.LightNavy, modifier = Modifier.size(20.dp))
    }
  }
}

@Composable
private fun Caption(text: String) {
  Text(text, color = Brand.Muted, fontSize = 13.sp, lineHeight = 18.sp)
}

@Composable
private fun StepCard(number: Int, step: CodeStep, status: StepStatus, picked: Boolean) {
  val shape = RoundedCornerShape(12.dp)
  Column(
      Modifier.fillMaxWidth()
          .clip(shape)
          .background(if (picked) Brand.LavenderLight else Color.White)
          .border(
              if (picked) 2.dp else 1.dp,
              if (picked) Brand.Violet else Brand.LightGreyBlue,
              shape,
          )
          .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
          Modifier.size(24.dp)
              .background(if (picked) Brand.Violet else Brand.Lavender, CircleShape),
          contentAlignment = Alignment.Center,
      ) {
        Text(
            "$number",
            color = if (picked) Color.White else Brand.VioletDeep,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
      }
      Text(
          step.title,
          modifier = Modifier.weight(1f),
          color = Brand.Navy,
          fontSize = 15.sp,
          lineHeight = 20.sp,
          fontWeight = FontWeight.SemiBold,
      )
      if (picked) {
        Text(
            "This event",
            modifier =
                Modifier.background(Brand.Violet, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
      }
    }
    CodeBlock(highlightKotlin(step.code), fontSize = 11.sp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      val dot =
          when {
            picked -> Brand.Violet
            status.ran -> EventType.FINISH.dot
            else -> Brand.LightGreyBlue
          }
      Box(Modifier.size(8.dp).background(dot, CircleShape))
      Text(status.text, color = Brand.Muted, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
    }
  }
}

private class StepStatus(val text: String, val ran: Boolean)

private fun stepStatus(step: CodeStep, log: ActivityLog, action: String): StepStatus {
  val times =
      if (step.key == "session" || step.key == "present") listOfNotNull(log.openedAt)
      else log.events.filter { it.type.callback == step.key }.map { it.time }
  val last = times.lastOrNull()?.let { clock(it, "HH:mm:ss") }
  return when {
    last == null && step.key in setOf("session", "present") ->
        StepStatus("Runs when you tap $action", ran = false)
    last == null -> StepStatus("Hasn't run yet", ran = false)
    times.size == 1 -> StepStatus("Ran at $last", ran = true)
    else -> StepStatus("Ran ${times.size} times, last at $last", ran = true)
  }
}

/** Dark and monospace. Code scrolls sideways, so its lines keep their shape. */
@Composable
internal fun CodeBlock(text: AnnotatedString, fontSize: TextUnit, wrap: Boolean = false) {
  Box(
      Modifier.fillMaxWidth()
          .background(Brand.Ink, RoundedCornerShape(8.dp))
          .then(if (wrap) Modifier else Modifier.horizontalScroll(rememberScrollState()))) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            color = CodeColors.Plain,
            fontFamily = FontFamily.Monospace,
            fontSize = fontSize,
            lineHeight = fontSize * 1.5f,
            softWrap = wrap,
        )
      }
}

@Composable
private fun NumberedCode(source: String) {
  val lines = source.trimEnd().lines()
  Row(
      Modifier.fillMaxWidth()
          .background(Brand.Ink, RoundedCornerShape(12.dp))
          .padding(vertical = 12.dp)) {
        Text(
            (1..lines.size).joinToString("\n"),
            modifier = Modifier.width(40.dp).padding(end = 10.dp),
            color = CodeColors.LineNumber,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            textAlign = TextAlign.End,
        )
        Text(
            highlightKotlin(lines.joinToString("\n")),
            modifier =
                Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(end = 12.dp),
            color = CodeColors.Plain,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            softWrap = false,
        )
      }
}

/**
 * A statement in an example's `open()` that the Code sheet shows as a step.
 *
 * @param key `session`, `present`, or the callback's name, such as `onCompletion`.
 */
internal class CodeStep(val key: String, val code: String) {
  val title: String
    get() =
        when (key) {
          "session" -> "Create a session"
          "onLaunch" -> "When Transact launches"
          "onInteraction" -> "On each screen view and action"
          "onDataRequest" -> "When Transact asks for data"
          "onAuthStatusUpdate" -> "When the user signs in"
          "onTaskStatusUpdate" -> "When a task's status changes"
          "onCompletion" -> "When Transact finishes or closes"
          "onCleanup" -> "After Transact closes"
          "present" -> "Open Transact"
          else -> key
        }
}

private val StepStart =
    Regex("""^\s*(?:val session = TransactSession\(|session\.(on\w+) = |session\.(present)\()""")

/** Each statement that sets up or presents the session, with the comments above it. */
internal fun codeSteps(source: String): List<CodeStep> {
  val lines = source.lines()
  val steps = mutableListOf<CodeStep>()
  var i = 0
  while (i < lines.size) {
    val match = StepStart.find(lines[i])
    if (match == null) {
      i++
      continue
    }
    var start = i
    while (start > 0 && lines[start - 1].trimStart().startsWith("//")) start--
    // The statement ends where its brackets close.
    var end = i
    var depth = 0
    while (true) {
      depth += lines[end].count { it in "({[" } - lines[end].count { it in ")}]" }
      if (depth <= 0 || end == lines.lastIndex) break
      end++
    }
    val key = match.groupValues[1].ifEmpty { match.groupValues[2] }.ifEmpty { "session" }
    steps += CodeStep(key, lines.subList(start, end + 1).joinToString("\n").trimIndent())
    i = end + 1
  }
  return steps
}

private object CodeColors {
  val Plain = Color(0xFFE4E6F5)
  val Keyword = Color(0xFFB9AEFF)
  val Type = Color(0xFF7FD7E6)
  val Call = Color(0xFF82C8FF)
  val Str = Color(0xFFA6E3AE)
  val Comment = Color(0xFF8E95C6)
  val LineNumber = Color(0xFF7A80B0)
}

private val Keywords =
    setOf(
        "as",
        "by",
        "class",
        "else",
        "false",
        "fun",
        "if",
        "import",
        "is",
        "null",
        "object",
        "override",
        "package",
        "private",
        "return",
        "suspend",
        "this",
        "true",
        "val",
        "var",
        "when")

private val KotlinToken = Regex(""""(?:[^"\\]|\\.)*"|[A-Za-z_]\w*|[^A-Za-z_"]+|.""")

/** Colors strings, keywords, types, calls and comments. Good enough for the examples' code. */
internal fun highlightKotlin(code: String): AnnotatedString = buildAnnotatedString {
  code.lines().forEachIndexed { index, line ->
    if (index > 0) append('\n')
    val trimmed = line.trimStart()
    if (trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*")) {
      withStyle(SpanStyle(color = CodeColors.Comment)) { append(line) }
      return@forEachIndexed
    }
    for (token in KotlinToken.findAll(line)) {
      val text = token.value
      val next = line.drop(token.range.last + 1).trimStart().firstOrNull()
      val color =
          when {
            text.startsWith('"') -> CodeColors.Str
            text in Keywords -> CodeColors.Keyword
            text.first().isUpperCase() -> CodeColors.Type
            text.first().isLetter() && (next == '(' || next == '{') -> CodeColors.Call
            else -> CodeColors.Plain
          }
      withStyle(SpanStyle(color = color)) { append(text) }
    }
  }
}

// A JSON key, a string, a data class's property name, or anything else.
private val DataToken =
    Regex("""("(?:[^"\\]|\\.)*")(?=\s*:)|("(?:[^"\\]|\\.)*")|(\w+)(?==)|\w+|[^"\w]+|.""")

/** Colors keys and strings, in JSON or a data class. */
internal fun highlightData(data: String): AnnotatedString = buildAnnotatedString {
  for (token in DataToken.findAll(data)) {
    val (key, string, property) = token.destructured
    val color =
        when {
          key.isNotEmpty() || property.isNotEmpty() -> CodeColors.Keyword
          string.isNotEmpty() -> CodeColors.Str
          else -> CodeColors.Plain
        }
    withStyle(SpanStyle(color = color)) { append(token.value) }
  }
}
