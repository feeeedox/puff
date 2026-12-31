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

package ovh.fedox.puff.controller.command

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.controller.Controller
import ovh.fedox.puff.controller.tui.view.SetupView

class SetupCommand(val controller: Controller) : Command {

  override val name: String = "setup"
  override val aliases: List<String> = emptyList()
  override val description: String = "Set up the cloud controller for the first time"
  override val usage: String = "setup"

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    if (!controller.configService.isFirstRun()) {
      log(LogLevel.ERROR, "Configuration already exists. Setup can only be run once.")
      return
    }

    controller.switchView(SetupView(controller))
  }
}