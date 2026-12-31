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

package ovh.fedox.puff.controller.command

import com.williamcallahan.tui4j.compat.lipgloss.Style
import com.williamcallahan.tui4j.compat.lipgloss.border.StandardBorder
import com.williamcallahan.tui4j.compat.lipgloss.table.Table
import java.time.Duration
import java.time.Instant
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.theme.Colors
import ovh.fedox.puff.console.tui.theme.Styles
import ovh.fedox.puff.controller.node.NodeRegistry

class NodesCommand(val nodeRegistry: NodeRegistry) : Command {

  override val name: String = "nodes"
  override val description: String = "See a list of all registered nodes"
  override val aliases: List<String> = listOf("node", "n")
  override val usage: String = "nodes"

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    val registeredNodes = nodeRegistry.nodes.size

    val title = Style.newStyle()
      .foreground(Colors.PRIMARY)
      .bold(true)
      .render("Nodes").plus(Styles.MUTED.render(" · $registeredNodes found"))

    val table = Table.create()
      .headers("Name", "Host", "Max Memory", "Last Seen", "Status")
      .border(StandardBorder.RoundedBorder)
      .borderStyle(
        Style.newStyle().foreground(Colors.GRAY)
      )
      .borderHeader(true)
      .borderColumn(true)
      .borderRow(false)
      .styleFunc { row, _ ->
        if (row == Table.HEADER_ROW) {
          Styles.TABLE_HEADER.copy()
        } else {
          Styles.TABLE_CELL.copy()
        }
      }

    nodeRegistry.nodes.forEach { (string, node) ->
      table.row(
        node.info.id,
        node.info.host,
        "${node.info.maxMemory} MB",
        Duration.between(node.lastSeen, Instant.now()).seconds.toString().plus("s ago"),
        if (node.online) Style.newStyle().foreground(Colors.GREEN).render("✔ Online")
        else Style.newStyle().foreground(Colors.RED).render("✖ Offline")
      )
    }

    log(LogLevel.INFO, title)
    log(LogLevel.INFO, table.render())
  }
}