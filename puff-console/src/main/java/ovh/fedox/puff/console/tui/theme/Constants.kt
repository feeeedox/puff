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
import ovh.fedox.puff.common.util.Util

object Constants {

  private val VERSION_TAG: String = Style.newStyle()
    .foreground(Colors.GRAY)
    .italic(true)
    .render("v${Util.VERSION}")

  val HEADER: String = """
    |                 ________
    |    ____  __  __/ __/ __/     $VERSION_TAG
    |   / __ \/ / / / /_/ /_  
    |  / /_/ / /_/ / __/ __/  
    | / .___/\__,_/_/ /_/     
    |/_/                      
  """.trimMargin()
}