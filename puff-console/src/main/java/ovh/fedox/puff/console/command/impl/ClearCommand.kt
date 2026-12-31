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
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.message.ClearLogMessage

class ClearCommand(val application: PuffApplication) : Command {

  override val name: String = "clear"
  override val aliases: List<String> = emptyList()
  override val description: String = "Clears the log"
  override val usage: String = "clear"

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    application.sendMessage(ClearLogMessage())
  }
}