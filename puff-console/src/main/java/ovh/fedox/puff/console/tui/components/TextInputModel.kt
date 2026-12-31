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

import com.williamcallahan.tui4j.compat.bubbles.textinput.EchoMode
import com.williamcallahan.tui4j.compat.bubbles.textinput.TextInput
import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.bubbletea.input.key.KeyType
import ovh.fedox.puff.console.tui.model.Confirmable
import ovh.fedox.puff.console.tui.theme.Styles

class TextInputModel(val question: String, val hidden: Boolean? = false) : Model, Confirmable {

  private var confirmed: Boolean = false
  private lateinit var textInput: TextInput

  override fun init(): Command? {
    textInput = TextInput()
    textInput.focus()

    if (hidden == true) {
      textInput.setEchoMode(EchoMode.EchoPassword)
      textInput.setEchoCharacter('•')
    }

    return null
  }

  override fun update(msg: Message?): UpdateResult<out Model?>? {
    if (msg is KeyPressMessage) {
      if (msg.key.type == KeyType.keyCR) {
        confirmed = true
        textInput.blur()
      }

      textInput.update(msg)
    }

    return UpdateResult.from(this)
  }

  override fun view(): String {
    if (confirmed) {
      return "${Styles.PRIMARY.render("✓")} ${Styles.MUTED.render(question)} ${
        Styles.PRIMARY.render(
          textInput.value()
        )
      }"
    }

    val prompt = "${Styles.PRIMARY.render("?")} ${Styles.BOLD.render(question)}"
    val hint = Styles.HINT.render("enter to confirm")

    return """
      $prompt

        ${textInput.view()}

        $hint
    """.trimIndent()
  }

  @Suppress("UNCHECKED_CAST")
  override fun <T> value(): T {
    return textInput.value() as T
  }

  override fun confirmed(): Boolean {
    return confirmed
  }
}