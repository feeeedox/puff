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

package ovh.fedox.puff.controller.command.impl

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.controller.command.CommandService
import ovh.fedox.puff.controller.command.model.Command
import ovh.fedox.puff.controller.tui.theme.Styles

class HelpCommand(val commandService: CommandService) : Command {

  override val name = "help"

  override val aliases = listOf("h", "?", "fuck", "wtf")

  override val description = "Displays help information for available commands"

  override val usage: String = "help [command]"

  override fun execute(
    args: List<String>,
    log: (LogLevel, String) -> Unit
  ) {
    if (args.isNotEmpty()) {
      val commandName = args[0]
      val command = commandService.commandByName(commandName)

      if (command != null) {
        log(LogLevel.INFO, "Command: ${command.name}")
        log(LogLevel.INFO, "Aliases: ${command.aliases.joinToString(", ")}")
        log(LogLevel.INFO, "Usage: ${command.usage}")
        log(LogLevel.INFO, "Description: ${command.description}")
      } else {
        log(LogLevel.ERROR, "Command '$commandName' not found.")
      }
    } else {
      log(LogLevel.INFO, "Available commands:")

      commandService.commands.forEach { command ->
        log(
          LogLevel.INFO,
          "${Styles.MUTED.render("~")} ${Styles.PRIMARY.render(command.usage)} ${
            Styles.MUTED.render(
              "-"
            )
          } ${command.description}"
        )
      }
    }
  }
}