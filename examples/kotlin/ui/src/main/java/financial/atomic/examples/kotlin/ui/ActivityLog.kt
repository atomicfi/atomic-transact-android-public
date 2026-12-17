package financial.atomic.examples.kotlin.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONObject

/** What an example's Activity section shows. Its view model adds an event from each callback. */
class ActivityLog {
  internal val events = mutableStateListOf<LogEvent>()

  /** When the button that opens Transact was last tapped, for the Code sheet. */
  internal var openedAt by mutableStateOf<Long?>(null)

  /**
   * @param detail A short line under the title, such as a task ID.
   * @param data What the callback received, shown when the event is tapped.
   */
  fun add(type: EventType, title: String, detail: String? = null, data: Any? = null) {
    events += LogEvent(type, title, detail, data?.let(::readable), System.currentTimeMillis())
  }

  internal fun clear() {
    events.clear()
    openedAt = null
  }
}

/** The kinds of event, each named for the callback that reports it. */
enum class EventType(
    internal val callback: String,
    internal val dot: Color,
    internal val ink: Color
) {
  LAUNCH("onLaunch", Color(0xFF6D4DF5), Color(0xFF4B2FC9)),
  INTERACTION("onInteraction", Color(0xFF2196F3), Color(0xFF0B5CAD)),
  DATA("onDataRequest", Color(0xFF4CAF50), Color(0xFF2E6B30)),
  AUTH("onAuthStatusUpdate", Color(0xFF3F51B5), Color(0xFF303F9F)),
  TASK("onTaskStatusUpdate", Color(0xFF00ACC1), Color(0xFF00616E)),
  FINISH("onCompletion", Color(0xFF26A69A), Color(0xFF00695C)),
  CLOSE("onCompletion", Color(0xFFFF9800), Color(0xFF8A4B00)),
  ERROR("onCompletion", Color(0xFFF44336), Color(0xFFB3261E)),
  CLEANUP("onCleanup", Color(0xFF8B8FA3), Color(0xFF4A4E69));

  internal val label = name.lowercase().replaceFirstChar { it.uppercase() }
}

internal class LogEvent(
    val type: EventType,
    val title: String,
    val detail: String?,
    val data: String?,
    val time: Long,
)

internal fun clock(time: Long, pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(time))

/** JSON with indents, or a data class with one property a line and no nulls. */
private fun readable(data: Any): String =
    if (data is JSONObject) data.toString(2)
    else
        buildString {
              val open = ArrayDeque<Char>()
              fun newline() = append('\n').append("  ".repeat(open.count { it == '(' }))
              val text = data.toString()
              var i = 0
              while (i < text.length) {
                val c = text[i]
                val next = text.getOrNull(i + 1)
                when {
                  c == '(' && next == ')' -> append("()").also { i++ }
                  c == '(' -> {
                    open.addLast(c)
                    append(c)
                    newline()
                  }
                  c == ')' && open.lastOrNull() == '(' -> {
                    open.removeLast()
                    newline()
                    append(c)
                  }
                  c == '[' -> append(c).also { open.addLast(c) }
                  c == ']' && open.lastOrNull() == '[' -> append(c).also { open.removeLast() }
                  c == ',' && next == ' ' && open.lastOrNull() == '(' -> newline().also { i++ }
                  else -> append(c)
                }
                i++
              }
            }
            .lines()
            .filterNot { it.trimEnd().endsWith("=null") }
            .joinToString("\n")
