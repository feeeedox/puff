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

package ovh.fedox.puff.controller.tui.view

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.bubbletea.input.key.KeyType
import com.williamcallahan.tui4j.compat.lipgloss.Style
import ovh.fedox.puff.controller.tui.message.GoBackMessage
import ovh.fedox.puff.controller.tui.theme.Colors
import ovh.fedox.puff.controller.tui.theme.Constants

class SetupView : Model {

  override fun init(): Command? {
    return Command.sequence()
  }

  override fun update(
    msg: Message?
  ): UpdateResult<out Model?>? {
    if (msg is KeyPressMessage && msg.key.type == KeyType.keyESC) {
      return UpdateResult.from(this, Command { GoBackMessage() })
    }

    return UpdateResult.from(this)
  }

  override fun view(): String {
    return "${Style.newStyle().foreground(Colors.PRIMARY).render(Constants.HEADER)}\n\nSetup View"
  }
}