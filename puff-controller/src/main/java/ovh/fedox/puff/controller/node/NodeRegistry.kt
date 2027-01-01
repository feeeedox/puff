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

package ovh.fedox.puff.controller.node

import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.common.node.NodeInfo
import ovh.fedox.puff.controller.Controller
import ovh.fedox.puff.controller.node.model.RegisteredNode

class NodeRegistry(val controller: Controller) {

  val nodes = ConcurrentHashMap<String, RegisteredNode>()

  private val scheduler = Executors.newSingleThreadScheduledExecutor { runnable ->
    Thread(runnable, "node-registry-cleanup").apply {
      isDaemon = true
    }
  }

  init {
    scheduler.scheduleAtFixedRate({
      cleanup()
    }, 0, 1, TimeUnit.HOURS)
  }

  fun startDispatcher() {
    val natsConnection = controller.natsService.connection

    val registerDispatcher = natsConnection.createDispatcher { message ->
      val data = String(message.data)
      val nodeInfo = Json.decodeFromString<NodeInfo>(data)

      val isNew = !nodes.containsKey(nodeInfo.id)
      this.register(nodeInfo)

      val action = if (isNew) "connected" else "re-registered"
      controller.log(LogLevel.INFO, "Node '${nodeInfo.id}' $action (${nodeInfo.host}).")

      natsConnection.publish(message.replyTo, true.toString().toByteArray())
    }

    registerDispatcher.subscribe("puff.node.register")

    val unregisterDispatcher = natsConnection.createDispatcher { message ->
      val nodeId = String(message.data)

      this.unregister(nodeId)

      controller.log(LogLevel.INFO, "Node '$nodeId' disconnected.")

      message.replyTo?.let { replyTo ->
        natsConnection.publish(replyTo, true.toString().toByteArray())
      }
    }

    unregisterDispatcher.subscribe("puff.node.unregister")

    val heartbeatDispatcher = natsConnection.createDispatcher { message ->
      val nodeId = message.data.decodeToString()

      if (!nodes.containsKey(nodeId)) {
        message.replyTo?.let { replyTo ->
          natsConnection.publish(replyTo, false.toString().toByteArray())
        }

        controller.log(LogLevel.WARN, "Heartbeat from unregistered node '$nodeId'. Requesting re-registration.")
        return@createDispatcher
      }

      heartbeat(nodeId)
      natsConnection.publish(message.replyTo, true.toString().toByteArray())
    }

    heartbeatDispatcher.subscribe("puff.node.heartbeat")
  }

  fun cleanup() {
    val cutoff = Instant.now().minus(Duration.ofHours(24))

    nodes.entries.removeIf { entry ->
      val lastSeen = entry.value.lastSeen
      if (lastSeen.isBefore(cutoff)) {
        controller.log(LogLevel.INFO, "Node '${entry.key}' removed due to inactivity.")
        true
      } else {
        false
      }
    }
  }

  fun shutdown() {
    scheduler.shutdownNow()
  }

  fun register(node: NodeInfo) {
    nodes[node.id] = RegisteredNode(info = node)
  }

  fun heartbeat(nodeId: String) {
    nodes[nodeId]?.lastSeen = Instant.now()
  }

  fun unregister(nodeId: String) {
    nodes.remove(nodeId)
  }

  fun get(id: String): RegisteredNode? {
    return nodes[id]
  }

  fun all(): List<RegisteredNode> {
    return nodes.values.toList()
  }
}