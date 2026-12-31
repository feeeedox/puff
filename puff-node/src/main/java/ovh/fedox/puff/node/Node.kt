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

package ovh.fedox.puff.node

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.node.command.SetupCommand
import ovh.fedox.puff.node.command.TimeoutCommand
import ovh.fedox.puff.node.config.NodeConfig
import ovh.fedox.puff.node.controller.ControllerService

class Node : PuffApplication(clientName = "puff-node") {

  lateinit var controllerService: ControllerService
  val nodeConfig get() = configService.get(NodeConfig::class)

  override fun loadConfigs() {
    configService.load("node.toml", "node") {
      NodeConfig()
    }
  }

  override fun registerCommands() {
    commandService.registerCommand(SetupCommand(this))
    commandService.registerCommand(TimeoutCommand(this))
  }

  override fun bootstrap() {
    this.controllerService = ControllerService(this)
    
    log(LogLevel.INFO, "Registering node with the controller...")
    controllerService.connect()
  }

  override fun shutdownHook() {
    log(LogLevel.INFO, "Unregistering node from the controller...")
    controllerService.disconnect()
  }

  companion object {

    @JvmStatic
    fun main(args: Array<String>) {
      Node().start()
    }
  }
}