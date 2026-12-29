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

package ovh.fedox.puff.controller.config

import com.electronwill.nightconfig.core.file.FileConfig
import kotlin.io.path.exists
import ovh.fedox.puff.controller.Controller

class ConfigService(val controller: Controller) {

  val config: FileConfig = FileConfig.of("config.toml")

  fun firstRun(): Boolean {
    return !controller.workingDirectory.resolve(".puff").exists()
  }

  fun loadConfig() {
    config.load()
  }
}