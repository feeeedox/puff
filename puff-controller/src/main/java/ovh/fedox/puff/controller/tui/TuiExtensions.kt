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

import com.williamcallahan.tui4j.compat.lipgloss.color.Color
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.controller.tui.theme.Colors

val LogLevel.color: Color
  get() = when (this) {
    LogLevel.DEBUG -> Colors.GREEN
    LogLevel.INFO  -> Colors.STONE
    LogLevel.WARN  -> Colors.YELLOW
    LogLevel.ERROR -> Colors.RED
  }