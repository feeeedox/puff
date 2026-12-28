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

package ovh.fedox.puff.controller

import com.williamcallahan.tui4j.compat.bubbletea.Program
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.concurrent.Executors
import ovh.fedox.puff.controller.config.ConfigService
import ovh.fedox.puff.controller.view.HomeView
import ovh.fedox.puff.tui.message.LogLevel
import ovh.fedox.puff.tui.message.LoggingMessage

class Controller {

  val config = ConfigService(this)
  val workingDirectory = Path.of(Controller::class.java.protectionDomain.codeSource.location.toURI()).parent
  private val executor = Executors.newVirtualThreadPerTaskExecutor()
  private lateinit var program: Program

  fun start() {
    program = Program(HomeView())

    executor.submit {
      bootstrap()
    }

    program.run()

    shutdown()
  }

  private fun bootstrap() {
    if (config.firstRun()) {
      log(LogLevel.WARN, "Welcome to Puff! Run 'setup' to complete initial configuration.")
    }
  }

  fun log(level: LogLevel, message: String) {
    program.send(LoggingMessage(LocalDateTime.now(), level, message))
  }

  private fun shutdown() {
    executor.shutdownNow()
  }

  companion object {

    @JvmStatic
    fun main(args: Array<String>) {
      val controller = Controller()
      controller.start()
    }
  }
}