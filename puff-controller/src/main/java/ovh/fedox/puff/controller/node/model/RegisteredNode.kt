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

package ovh.fedox.puff.controller.node.model

import java.time.Duration
import java.time.Instant
import ovh.fedox.puff.common.node.NodeInfo

data class RegisteredNode(
  val info: NodeInfo,

  @Volatile
  var lastSeen: Instant = Instant.now()
) {

  val online: Boolean
    get() = Duration.between(lastSeen, Instant.now()).seconds < 15
}