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

package ovh.fedox.puff.controller.view

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.lipgloss.Style
import ovh.fedox.puff.tui.Colors
import ovh.fedox.puff.tui.Constants
import ovh.fedox.puff.tui.message.LoggingMessage

class HomeView : Model {

  private val logMessages = mutableListOf<LoggingMessage>()

  override fun init(): Command? {
    return Command.sequence()
  }

  override fun update(msg: Message): UpdateResult<out Model?> {

    if (msg is LoggingMessage) {
      logMessages.add(msg)
    }

    return UpdateResult.from(this)
  }

  override fun view(): String {
    return "${Style.newStyle().foreground(Colors.PRIMARY).render(Constants.HEADER)}\n\n${
      logMessages.joinToString(
        "\n"
      ) { it.format() }
    }"
  }
}