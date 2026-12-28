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

package ovh.fedox.puff.controller.command.model

import ovh.fedox.puff.tui.message.LogLevel

interface Command {

  val name: String
  val aliases: List<String>
  val description: String
  val usage: String
  val minArgs: Int?
    get() = null
  val maxArgs: Int?
    get() = null

  fun execute(args: List<String>, log: (LogLevel, String) -> Unit)
}