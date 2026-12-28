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

import ovh.fedox.puff.controller.Controller
import ovh.fedox.puff.controller.command.model.Command
import ovh.fedox.puff.tui.message.LogLevel

class StopCommand(val controller: Controller) : Command {

  override val name: String = "stop"
  override val aliases: List<String> = listOf("exit", "quit")
  override val description: String = "Stops the controller and exits the application"
  override val usage: String = "stop"

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    log(LogLevel.INFO, "Goodbye! <3")
    controller.stop()
  }
}