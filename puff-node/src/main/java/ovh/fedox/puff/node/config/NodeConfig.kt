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

package ovh.fedox.puff.node.config

data class NodeConfig(
  var name: String = "node-01",
  var host: String = "127.0.0.1",
  var maxMemory: Long = 1024 * 1024 * 1024, // 1 GB
)