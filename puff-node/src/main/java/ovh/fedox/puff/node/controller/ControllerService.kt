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

package ovh.fedox.puff.node.controller

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import ovh.fedox.puff.common.config.ConfigService
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.common.node.NodeInfo
import ovh.fedox.puff.node.Node
import ovh.fedox.puff.node.config.NodeConfig

class ControllerService(
  val node: Node, val configService: ConfigService = node.configService
) {

  private val scheduler = Executors.newSingleThreadScheduledExecutor()
  private var heartbeatTask: ScheduledFuture<*>? = null

  init {
    val dispatcher = node.natsService.connection.createDispatcher { message ->
      node.log(LogLevel.INFO, "Controller is ready. Registering node...")
      this.connect()
    }

    dispatcher.subscribe("puff.controller.ready")
  }

  fun disconnect() {
    scheduler.shutdown()
    node.natsService.connection.publish("puff.node.unregister", node.nodeConfig.name.toByteArray())
    node.log(LogLevel.INFO, "Node unregistered from the controller.")
  }

  fun connect() {
    val nodeConfig = configService.get(NodeConfig::class)

    val nodeInfo = NodeInfo(
      id = nodeConfig.name,
      host = nodeConfig.host,
      maxMemory = nodeConfig.maxMemory,
      allocatedMemory = Runtime.getRuntime().totalMemory()
    )

    startHeartbeat()

    node.natsService.connection.request(
      "puff.node.register",
      Json.encodeToString(nodeInfo).toByteArray()
    ).thenAccept { message ->
      val response = String(message.data).toBoolean()
      if (response) {
        node.log(LogLevel.INFO, "Registered with controller as '${nodeConfig.name}'.")
      } else {
        node.log(LogLevel.ERROR, "Controller rejected registration for '${nodeConfig.name}'.")
      }
    }.exceptionally { ex ->
      node.log(LogLevel.WARN, "Controller unreachable (${formatError(ex)}). Will keep retrying...")
      null
    }
  }

  fun startHeartbeat() {
    heartbeatTask?.cancel(false)
    val nodeName = node.nodeConfig.name

    heartbeatTask = scheduler.scheduleAtFixedRate({
      val request = node.natsService.connection.request(
        "puff.node.heartbeat",
        nodeName.toByteArray()
      )

      request.thenAccept { message ->
        val response = String(message.data).toBoolean()
        if (!response) {
          node.log(LogLevel.WARN, "Controller does not recognize '$nodeName'. Re-registering...")
          connect()
        }
      }.exceptionally { ex ->
        node.log(LogLevel.WARN, "Heartbeat failed (${formatError(ex)}). Retrying in 5s...")
        null
      }
    }, 5, 5, TimeUnit.SECONDS)
  }

  private fun formatError(ex: Throwable): String {
    return when (val cause = ex.cause ?: ex) {
      is java.util.concurrent.CancellationException -> "Controller did not respond (timeout or offline)"
      is java.util.concurrent.TimeoutException      -> "Controller timed out"
      else                                          -> cause.message ?: cause.javaClass.simpleName
    }
  }
}