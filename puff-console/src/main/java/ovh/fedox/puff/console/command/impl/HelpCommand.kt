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

package ovh.fedox.puff.console.command.impl

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.command.CommandService
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.theme.Styles

class HelpCommand(val commandService: CommandService) : Command {

  override val name = "help"
  override val aliases = listOf("h", "?")
  override val description = "Displays help information for available commands"
  override val usage: String = "help [command]"

  private fun formatLine(command: Command, prefix: String = "~"): String {
    val label = command.usage ?: command.name
    val desc = command.description?.takeIf { it.isNotBlank() }
      ?.let { " ${Styles.MUTED.render("-")} $it" }
      .orEmpty()

    return "${Styles.MUTED.render(prefix)} ${Styles.PRIMARY.render(label)}$desc"
  }

  override fun execute(
    args: List<String>,
    log: (LogLevel, String) -> Unit
  ) {
    if (args.isNotEmpty()) {
      val commandName = args[0]
      val command = commandService.commandByName(commandName)

      if (command == null) {
        log(LogLevel.ERROR, "Command '$commandName' not found.")
        return
      }

      log(LogLevel.INFO, "Command: ${command.name}")
      if (command.aliases.isNotEmpty()) {
        log(LogLevel.INFO, "Aliases: ${command.aliases.joinToString(", ")}")
      }
      log(LogLevel.INFO, "Usage: ${command.usage ?: command.name}")
      command.description?.takeIf { it.isNotBlank() }?.let {
        log(LogLevel.INFO, "Description: $it")
      }

      if (command.subcommands.isNotEmpty()) {
        log(LogLevel.INFO, "Subcommands:")
        command.subcommands.forEach { subcommand ->
          log(LogLevel.INFO, "  ${formatLine(subcommand)}")
        }
      }
    } else {
      log(LogLevel.INFO, "Available commands:")

      commandService.commands.forEach { command ->
        log(LogLevel.INFO, formatLine(command))
        command.subcommands.forEach { subcommand ->
          log(LogLevel.INFO, "  ${formatLine(subcommand, prefix = "↳")}")
        }
      }
    }
  }
}
