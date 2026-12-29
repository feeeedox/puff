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

package ovh.fedox.puff.controller.tui.theme

import com.williamcallahan.tui4j.compat.lipgloss.Style

object Styles {

  val MUTED: Style = Style.newStyle().foreground(Colors.GRAY)
  val PRIMARY: Style = Style.newStyle().foreground(Colors.PRIMARY)
}