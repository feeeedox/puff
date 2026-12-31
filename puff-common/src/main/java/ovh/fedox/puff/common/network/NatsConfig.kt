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

package ovh.fedox.puff.common.network

import com.electronwill.nightconfig.core.serde.annotations.SerdeSkipDeserializingIf
import com.electronwill.nightconfig.core.serde.annotations.SerdeSkipDeserializingIf.SkipDeIf
import com.electronwill.nightconfig.core.serde.annotations.SerdeSkipSerializingIf
import com.electronwill.nightconfig.core.serde.annotations.SerdeSkipSerializingIf.SkipSerIf

data class NatsConfig(
  var host: String = "localhost",
  var port: Int = 4222,
  var usePassword: Boolean = false,

  @field:SerdeSkipSerializingIf(SkipSerIf.IS_NULL)
  @field:SerdeSkipDeserializingIf(SkipDeIf.IS_MISSING)
  var username: String? = null,

  @field:SerdeSkipSerializingIf(SkipSerIf.IS_NULL)
  @field:SerdeSkipDeserializingIf(SkipDeIf.IS_MISSING)
  var password: String? = null,

  @field:SerdeSkipSerializingIf(SkipSerIf.IS_NULL)
  @field:SerdeSkipDeserializingIf(SkipDeIf.IS_MISSING)
  var token: String? = null
)