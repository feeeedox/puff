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

import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.Program
import com.williamcallahan.tui4j.compat.bubbletea.QuitMessage
import java.nio.file.Path
import java.time.LocalDateTime
import java.util.concurrent.Executors
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.controller.command.CommandService
import ovh.fedox.puff.controller.command.impl.ClearCommand
import ovh.fedox.puff.controller.command.impl.EchoCommand
import ovh.fedox.puff.controller.command.impl.HelpCommand
import ovh.fedox.puff.controller.command.impl.SetupCommand
import ovh.fedox.puff.controller.command.impl.StopCommand
import ovh.fedox.puff.controller.command.impl.TestCommand
import ovh.fedox.puff.controller.config.ConfigService
import ovh.fedox.puff.controller.tui.AppModel
import ovh.fedox.puff.controller.tui.message.LoggingMessage
import ovh.fedox.puff.controller.tui.message.SwitchViewMessage
import ovh.fedox.puff.controller.tui.view.HomeView

class Controller {

  val configService = ConfigService(this)
  val commands = CommandService()

  val workingDirectory: Path = Path.of(Controller::class.java.protectionDomain.codeSource.location.toURI()).parent
  private val executor = Executors.newVirtualThreadPerTaskExecutor()
  private lateinit var program: Program

  fun start() {
    program = Program(AppModel(HomeView(commands)))

    Runtime.getRuntime().addShutdownHook(Thread {
      shutdown()
    })

    executor.submit {
      try {
        bootstrap()
      } catch (e: Exception) {
        log(LogLevel.ERROR, "Error during bootstrap: ${e.message}")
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

  private fun bootstrap() {
    if (configService.firstRun()) log(LogLevel.WARN, "Welcome to Puff! Run 'setup' to complete initial configuration.")
    configService.loadConfig()

    registerCommands()
  }

  private fun registerCommands() {
    commands.registerCommand(TestCommand())
    commands.registerCommand(EchoCommand())
    commands.registerCommand(HelpCommand(commands))
    commands.registerCommand(ClearCommand(this))
    commands.registerCommand(SetupCommand(this))
    commands.registerCommand(StopCommand(this))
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