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

package ovh.fedox.puff.console.tui.components

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.lipgloss.Style
import ovh.fedox.puff.console.tui.model.Confirmable
import ovh.fedox.puff.console.tui.theme.Colors
import ovh.fedox.puff.console.tui.theme.Styles

class YesNoModel(
  val question: String,
  defaultValue: Boolean,
  val warning: String? = null
) : Model, Confirmable {

  private var value: Boolean = defaultValue
  private var confirmed: Boolean = false

  override fun init(): Command? {
    return null
  }

  override fun update(msg: Message?): UpdateResult<out Model?>? {
    if (msg is KeyPressMessage) {
      when (msg.key.toString()) {
        "left", "right", "h", "l", "tab" -> value = !value
        "y", "Y"                         -> value = true
        "n", "N"                         -> value = false
        "enter"                          -> confirmed = true
      }
    }
    return UpdateResult.from(this)
  }

  override fun view(): String {
    if (confirmed) {
      val answer = if (value) "Yes" else "No"
      return "${Styles.PRIMARY.render("✓")} ${Styles.MUTED.render(question)} ${Styles.PRIMARY.render(answer)}"
    }

    val prompt = "${Styles.PRIMARY.render("?")} ${Styles.BOLD.render(question)}"
    val yesBtn = renderButton("Yes", active = value)
    val noBtn = renderButton("No", active = !value)
    val hint = Styles.HINT.render("←/→ or tab to toggle • enter to confirm")

    val warningBlock = if (!warning.isNullOrBlank()) {
      val bar = Style.newStyle().foreground(Colors.RED).bold(true).render("┃")
      val text = Style.newStyle().foreground(Colors.RED).render(warning)
      "\n  $bar $text\n"
    } else {
      "\n"
    }

    return buildString {
      appendLine(prompt)
      appendLine(warningBlock)
      appendLine("  $yesBtn  $noBtn")
      appendLine()
      append("  $hint")
    }
  }

  private fun renderButton(label: String, active: Boolean): String {
    val style = if (active) Styles.BUTTON_ACTIVE else Styles.BUTTON_INACTIVE
    return style.render(label)
  }

  override fun confirmed(): Boolean {
    return confirmed
  }

  override fun <T> value(): T {
    @Suppress("UNCHECKED_CAST")
    return value as T
  }
}
