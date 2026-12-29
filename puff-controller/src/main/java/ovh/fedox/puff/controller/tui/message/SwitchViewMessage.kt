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

package ovh.fedox.puff.controller.tui.message

import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model

data class SwitchViewMessage(
  val view: Model
) : Message