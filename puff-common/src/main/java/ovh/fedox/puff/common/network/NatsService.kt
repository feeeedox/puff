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

import io.nats.client.Connection
import io.nats.client.ConnectionListener
import io.nats.client.ErrorListener
import io.nats.client.Nats
import io.nats.client.Options
import java.time.Duration
import ovh.fedox.puff.common.log.LogLevel

class NatsService(
  private val natsConfig: NatsConfig,
  private val instanceName: String,
  private val log: (LogLevel, String) -> Unit
) {

  lateinit var connection: Connection

  fun connect() {
    val optionBuilder = Options.Builder()
      .server("nats://${natsConfig.host}:${natsConfig.port}")
      .connectionName(instanceName)
      .reconnectWait(Duration.ofSeconds(2))
      .maxReconnects(-1)

      .connectionListener { connection, type ->
        when (type) {
          ConnectionListener.Events.CONNECTED    -> log(
            LogLevel.INFO, "Connected to NATS server at ${connection.connectedUrl}"
          )

          ConnectionListener.Events.RECONNECTED  -> log(
            LogLevel.INFO, "Reconnected to NATS server at ${connection.connectedUrl}"
          )

          ConnectionListener.Events.DISCONNECTED -> log(
            LogLevel.WARN, "Disconnected from NATS server."
          )

          ConnectionListener.Events.CLOSED       -> log(
            LogLevel.WARN, "Connection to NATS server closed."
          )

          else                                   -> {}
        }
      }
      .errorListener(object : ErrorListener {
        override fun errorOccurred(conn: Connection?, error: String?) {
          log(LogLevel.ERROR, "NATS Error: $error")
        }
      })

    if (natsConfig.usePassword) {
      optionBuilder.userInfo(natsConfig.username, natsConfig.password)
    } else {
      optionBuilder.token(natsConfig.token?.toCharArray())
    }

    connection = Nats.connect(optionBuilder.build())
  }

  fun disconnect() {
    if (!::connection.isInitialized || connection.status == Connection.Status.CLOSED) return

    try {
      if (connection.status == Connection.Status.CONNECTED) {
        connection.drain(Duration.ofSeconds(3))
      } else {
        connection.close()
      }
    } catch (e: Exception) {
      connection.close()
    }
  }
}