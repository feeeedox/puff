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

package ovh.fedox.puff.common.node

import kotlinx.serialization.Serializable

@Serializable
data class NodeInfo(
  val id: String,
  val host: String,
  val maxMemory: Long,
  val allocatedMemory: Long
)