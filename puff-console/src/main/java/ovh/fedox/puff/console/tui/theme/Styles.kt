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

package ovh.fedox.puff.console.tui.theme

import com.williamcallahan.tui4j.compat.lipgloss.Style

object Styles {

  val MUTED: Style = Style.newStyle().foreground(Colors.GRAY)
  val ERROR: Style = Style.newStyle().foreground(Colors.RED)
  val PRIMARY: Style = Style.newStyle().foreground(Colors.PRIMARY)
  val BOLD: Style = Style.newStyle().bold(true).foreground(Colors.WHITE)

  val HEADER: String = Style.newStyle().foreground(Colors.PRIMARY).render(Constants.HEADER)

  val TABLE_HEADER: Style = Style.newStyle()
    .foreground(Colors.PRIMARY)
    .padding(0, 1)
    .bold(true)

  val TABLE_CELL_SELECTED: Style = Style.newStyle().bold(true).foreground(Colors.PRIMARY)
  val TABLE_CELL: Style = Style.newStyle().foreground(Colors.WHITE).padding(0, 1)

  val ERROR_BG: Style = Style.newStyle().foreground(Colors.WHITE).background(
    Colors.RED
  ).bold(true)
    .paddingLeft(1)
    .paddingRight(1)

  val BUTTON_ACTIVE: Style = Style.newStyle()
    .foreground(Colors.BLACK)
    .background(Colors.PRIMARY)
    .bold(true)
    .padding(0, 2)

  val BUTTON_INACTIVE: Style = Style.newStyle()
    .foreground(Colors.GRAY)
    .padding(0, 2)

  val HINT: Style = Style.newStyle()
    .italic(true)
    .foreground(Colors.STONE)
}