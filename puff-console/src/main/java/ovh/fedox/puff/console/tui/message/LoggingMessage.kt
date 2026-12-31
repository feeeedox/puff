/*
 * Copyright (c) 2026 Florian Ohldag
 *
 * Licensed under the GNU General Public License, Version 3.0 (GPLv3).
 * Any redistribution or modified version must keep this notice intact
 * and remain under the same license terms.
 *
 * Details: https://www.gnu.org/licenses/gpl-3.0.html
 * Contact: florian@familie-ohldag.de
 */

package ovh.fedox.puff.console.tui.message

import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.lipgloss.Style
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.tui.color
import ovh.fedox.puff.console.tui.theme.Colors

class LoggingMessage(
  val timestamp: LocalDateTime,
  val level: LogLevel,
  val message: String,
) : Message {

  fun format(): String {
    val time = TIME_STYLE.render(timestamp.format(TIME_FORMATTER))
    val lvl = Style.newStyle()
      .foreground(level.color)
      .render(level.name.padEnd(MAX_LEVEL_LENGTH))
    val prefix = "$time [$lvl] "

    return message
      .lineSequence()
      .joinToString("\n") { line ->
        "$prefix${MSG_STYLE.render(line)}"
      }
  }

  private companion object {

    val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
    val TIME_STYLE: Style = Style.newStyle().faint(true)
    val MSG_STYLE: Style = Style.newStyle().foreground(Colors.WHITE)
    const val MAX_LEVEL_LENGTH = 5
  }
}
