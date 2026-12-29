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

package ovh.fedox.puff.controller.tui

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import ovh.fedox.puff.controller.tui.message.GoBackMessage
import ovh.fedox.puff.controller.tui.message.SwitchViewMessage

class AppModel(private var currentView: Model) : Model {

  private val history = ArrayDeque<Model>()

  override fun init(): Command? {
    return currentView.init()
  }

  override fun update(msg: Message?): UpdateResult<out Model?>? {
    if (msg is SwitchViewMessage) {
      history.addLast(currentView)
      currentView = msg.view
      return UpdateResult.from(this, currentView.init())
    }

    if (msg is GoBackMessage && history.isNotEmpty()) {
      currentView = history.removeLast()
      return UpdateResult.from(this, null)
    }

    val result = currentView.update(msg)
    return UpdateResult.from(this, result?.command)
  }

  override fun view(): String? {
    return currentView.view()
  }
}