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

package ovh.fedox.puff.console.tui.view

import com.williamcallahan.tui4j.compat.bubbles.textinput.TextInput
import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.bubbletea.WindowSizeMessage
import com.williamcallahan.tui4j.compat.bubbletea.input.key.KeyType
import com.williamcallahan.tui4j.compat.lipgloss.Style
import java.time.LocalDateTime
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.command.CommandService
import ovh.fedox.puff.console.tui.message.ClearLogMessage
import ovh.fedox.puff.console.tui.message.LoggingMessage
import ovh.fedox.puff.console.tui.theme.Colors
import ovh.fedox.puff.console.tui.theme.Styles

class HomeView(val commands: CommandService) : Model {

  private val logMessages = mutableListOf<LoggingMessage>()

  lateinit var textInput: TextInput

  private var lastCommand: String? = null
  private var terminalWidth: Int = 80

  override fun init(): Command? {
    textInput = TextInput()
    textInput.setPlaceholder("Type a command...")
    textInput.focus()
    textInput.setPrompt("~ ❯ ")
    textInput.setPromptStyle(Style.newStyle().foreground(Colors.PRIMARY))

    textInput.setShowSuggestions(true)
    textInput.setSuggestions(commands.commands.map { it.name }.toTypedArray())

    return Command.sequence()
  }

  override fun update(msg: Message): UpdateResult<out Model?> {
    if (msg is WindowSizeMessage) {
      terminalWidth = msg.width()
      textInput.setWidth((terminalWidth - 4).coerceAtLeast(10))
    }

    if (msg is LoggingMessage) {
      logMessages.add(msg)
    }

    if (msg is ClearLogMessage) {
      logMessages.clear()
    }

    if (msg is KeyPressMessage) {

      when (msg.key.type) {
        KeyType.KeyUp   -> {
          lastCommand?.let {
            textInput.setValue(it)
          }
        }

        KeyType.KeyDown -> {
          textInput.setValue("")
        }

        KeyType.keyCR   -> { // this seems to be the enter key, idk if it's the same on all platforms, but it works on my machine 🤷
          val textInputValue = textInput.value().trim()
          textInput.setValue("")

          lastCommand = textInputValue

          val command = textInputValue.split(" ")[0]

          if (!commands.exists(command)) {
            logMessages.add(LoggingMessage(LocalDateTime.now(), LogLevel.ERROR, "Command not found: $command"))
          }

          if (commands.exists(command)) {
            commands.executeCommand(command, textInputValue.split(" ").drop(1)) { level, string ->
              logMessages.add(LoggingMessage(LocalDateTime.now(), level, string))
            }
          }
        }

        else            -> {}
      }

      textInput.update(msg)
    }

    return UpdateResult.from(this)
  }

  override fun view(): String {
    val logStyle = Style.newStyle().width(terminalWidth)

    val logs = logMessages.joinToString("\n") {
      logStyle.render(it.format())
    }

    return "${Styles.HEADER}\n\n$logs\n\n${textInput.view()}"
  }
}