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

package ovh.fedox.puff.console

import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.Program
import com.williamcallahan.tui4j.compat.bubbletea.QuitMessage
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import ovh.fedox.puff.common.config.ConfigService
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.common.network.NatsConfig
import ovh.fedox.puff.common.network.NatsService
import ovh.fedox.puff.console.command.CommandService
import ovh.fedox.puff.console.tui.AppModel
import ovh.fedox.puff.console.tui.message.LoggingMessage
import ovh.fedox.puff.console.tui.message.SwitchViewMessage
import ovh.fedox.puff.console.tui.view.HomeView

abstract class PuffApplication(
  private val clientName: String, val workingDirectory: Path = Path.of("").toAbsolutePath().normalize()
) {

  val commandService = CommandService(this)
  val configService = ConfigService(workingDirectory)

  private val executor = Executors.newVirtualThreadPerTaskExecutor()
  private val isShuttingDown = AtomicBoolean(false)

  protected lateinit var program: Program
  lateinit var natsService: NatsService

  fun start() {
    print("\u001B[H\u001B[2J")
    System.out.flush()
    program = Program(AppModel(HomeView(commandService)))

    Runtime.getRuntime().addShutdownHook(Thread {
      shutdown()
    })

    executor.submit {
      try {
        initialize()
      } catch (e: Throwable) {
        log(LogLevel.ERROR, "Error during initialize: ${e::class.simpleName}: ${e.message}")
        e.printStackTrace()
      }
    }

    program.run()
    shutdown()
  }

  fun switchView(view: Model) {
    program.send(SwitchViewMessage(view))
  }

  fun stop() {
    program.send(QuitMessage())
    shutdown()
  }

  fun sendMessage(message: Message) {
    program.send(message)
  }

  fun log(level: LogLevel, message: String) {
    program.send(LoggingMessage(LocalDateTime.now(), level, message))
  }

  private fun initialize() {
    registerCommands()

    if (configService.isFirstRun()) {
      log(LogLevel.WARN, "Welcome to Puff! Run 'setup' to complete initial configuration.")
      return
    }

    configService.load("network.toml", "nats") {
      NatsConfig()
    }

    loadConfigs()

    natsService = NatsService(
      configService.get(NatsConfig::class),
      clientName,
      this::log
    )

    natsService.connect()
    bootstrap()
  }

  private fun shutdown() {
    if (!isShuttingDown.compareAndSet(false, true)) return

    if (::natsService.isInitialized) {
      natsService.disconnect()
    }

    shutdownHook()

    executor.shutdownNow()
  }

  protected open fun registerCommands() {}
  protected open fun loadConfigs() {}
  protected open fun shutdownHook() {}
  protected abstract fun bootstrap()
}