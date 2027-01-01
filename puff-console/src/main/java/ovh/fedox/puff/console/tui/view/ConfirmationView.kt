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

package ovh.fedox.puff.console.tui.view

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.KeyPressMessage
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import com.williamcallahan.tui4j.compat.bubbletea.WindowSizeMessage
import com.williamcallahan.tui4j.compat.lipgloss.Style
import ovh.fedox.puff.console.tui.components.YesNoModel
import ovh.fedox.puff.console.tui.theme.Styles

class ConfirmationView(
  prompt: String, defaultValue: Boolean = true, val warning: String? = null, val onConfirm: () -> Unit,
  val onCancel: () -> Unit
) : Model {

  private var terminalWidth: Int = 140
  val yesNoModel = YesNoModel(prompt, defaultValue, warning)

  override fun init(): Command? {
    return null
  }

  override fun update(
    msg: Message?
  ): UpdateResult<out Model?>? {
    if (msg is WindowSizeMessage) {
      terminalWidth = msg.width()
    }

    if (msg is KeyPressMessage) {
      yesNoModel.update(msg)

      if (yesNoModel.confirmed()) {
        if (yesNoModel.value()) {
          onConfirm()
        } else {
          onCancel()
        }
      }

      return UpdateResult.from(this)
    }

    return UpdateResult.from(this)
  }

  override fun view(): String {
    val wrapStyle = Style.newStyle().width(terminalWidth)
    return wrapStyle.render(Styles.HEADER.plus("\n\n").plus(yesNoModel.view()))
  }
}