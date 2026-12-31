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

package ovh.fedox.puff.console.command

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.console.command.impl.ClearCommand
import ovh.fedox.puff.console.command.impl.HelpCommand
import ovh.fedox.puff.console.command.impl.StopCommand
import ovh.fedox.puff.console.command.model.Command

class CommandService(val application: PuffApplication) {

  val commands = mutableListOf<Command>()

  init {
    registerCommand(HelpCommand(this))
    registerCommand(StopCommand(application))
    registerCommand(ClearCommand(application))
  }

  fun registerCommand(command: Command) {
    commands.add(command)
  }

  fun exists(name: String): Boolean {
    return commands.any { it.name == name || it.aliases.contains(name) }
  }

  fun commandByName(name: String): Command? {
    return commands.firstOrNull { it.name == name || it.aliases.contains(name) }
  }

  fun executeCommand(name: String, args: List<String>, logger: (LogLevel, String) -> Unit) {
    val command = commandByName(name) ?: return

    val minArgs = command.minArgs
    val maxArgs = command.maxArgs
    val usage = command.usage

    if (minArgs != null && args.size < minArgs) {
      logger(LogLevel.ERROR, "Not enough arguments for command '$name'. Usage: $usage")
      return
    }

    if (maxArgs != null && args.size > maxArgs) {
      logger(LogLevel.ERROR, "Too many arguments for command '$name'. Usage: $usage")
      return
    }

    command.execute(args) { level, message ->
      logger(level, message)
    }
  }
}