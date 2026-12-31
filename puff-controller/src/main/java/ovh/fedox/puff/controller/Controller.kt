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

import java.nio.file.Path
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.controller.command.NodesCommand
import ovh.fedox.puff.controller.command.SetupCommand
import ovh.fedox.puff.controller.node.NodeRegistry

class Controller : PuffApplication(
  clientName = "puff-controller",
  workingDirectory = Path.of(Controller::class.java.protectionDomain.codeSource.location.toURI()).parent
) {

  private val nodeRegistry = NodeRegistry(this)

  override fun registerCommands() {
    commandService.registerCommand(NodesCommand(nodeRegistry))
    commandService.registerCommand(SetupCommand(this))
  }

  override fun bootstrap() {
    nodeRegistry.startDispatcher()

    natsService.connection.publish("puff.controller.ready", byteArrayOf())
    //
    // val dispatcher = natsService.connection.createDispatcher { msg ->
    //   val message = String(msg.data)
    //   val nodeInfo = Json.decodeFromString<NodeInfo>(message)
    //
    //   val megabytesAllocated = nodeInfo.allocatedMemory / (1024 * 1024)
    //   val megabytesMax = nodeInfo.maxMemory
    //
    //   log(
    //     LogLevel.DEBUG,
    //     "Node registered: ${nodeInfo.id} at ${nodeInfo.host} with $megabytesAllocated/$megabytesMax MB allocated."
    //   )
    // }
    //
    // dispatcher.subscribe("puff.node.register")
  }

  companion object {

    @JvmStatic
    fun main(args: Array<String>) {
      Controller().start()
    }
  }
}