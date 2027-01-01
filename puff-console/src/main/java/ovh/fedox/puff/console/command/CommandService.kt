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
    if (exists(command.name)) {
      throw IllegalArgumentException("Command with name '${command.name}' already exists.")
    }

    if (command.aliases.any { exists(it) }) {
      throw IllegalArgumentException("Command with alias '${command.aliases.first { exists(it) }}' already exists.")
    }

    if (command.subcommands.any { exists(it.name) }) {
      throw IllegalArgumentException(
        "Subcommand with name '${command.subcommands.first { exists(it.name) }.name}' already exists."
      )
    }

    if (command.subcommands.any { it.subcommands.isNotEmpty() }) {
      throw IllegalArgumentException("Subcommands cannot have subcommands.")
    }

    if (command.subcommands.any { it.aliases.isNotEmpty() }) {
      throw IllegalArgumentException("Subcommands cannot have aliases.")
    }

    commands.add(command)
  }

  fun exists(name: String): Boolean {
    return commands.any { it.name == name || it.aliases.contains(name) }
  }

  fun commandByName(name: String): Command? {
    return commands.firstOrNull { it.name == name || it.aliases.contains(name) }
  }

  fun executeCommand(name: String, args: List<String>, logger: (LogLevel, String) -> Unit) {
    val command = commandByName(name) ?: run {
      logger(LogLevel.ERROR, "Unknown command '$name'.")
      return
    }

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

    if (command.subcommands.isNotEmpty() && args.isNotEmpty()) {
      val subcommandName = args[0]
      val subcommand =
        command.subcommands.firstOrNull { it.name == subcommandName || it.aliases.contains(subcommandName) }

      if (subcommand != null) {
        val subcommandArgs = args.drop(1)

        val minSubArgs = subcommand.minArgs
        val maxSubArgs = subcommand.maxArgs

        if (minSubArgs != null && subcommandArgs.size < minSubArgs) {
          logger(LogLevel.ERROR, "Not enough arguments for subcommand '$subcommandName'. Usage: ${subcommand.usage}")
          return
        }

        if (maxSubArgs != null && subcommandArgs.size > maxSubArgs) {
          logger(LogLevel.ERROR, "Too many arguments for subcommand '$subcommandName'. Usage: ${subcommand.usage}")
          return
        }

        subcommand.execute(subcommandArgs, logger)
        return
      } else {
        logger(LogLevel.ERROR, "Unknown subcommand '$subcommandName' for command '$name'.")
        return
      }
    }

    command.execute(args, logger)
  }
}
