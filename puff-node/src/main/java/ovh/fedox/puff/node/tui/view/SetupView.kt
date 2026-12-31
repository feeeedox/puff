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

package ovh.fedox.puff.node.tui.view

import com.williamcallahan.tui4j.compat.bubbletea.Command
import com.williamcallahan.tui4j.compat.bubbletea.Message
import com.williamcallahan.tui4j.compat.bubbletea.Model
import com.williamcallahan.tui4j.compat.bubbletea.UpdateResult
import java.time.LocalDateTime
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.common.network.NatsConfig
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.console.tui.components.TextInputModel
import ovh.fedox.puff.console.tui.components.YesNoModel
import ovh.fedox.puff.console.tui.message.GoBackMessage
import ovh.fedox.puff.console.tui.message.LoggingMessage
import ovh.fedox.puff.console.tui.model.Confirmable
import ovh.fedox.puff.console.tui.theme.Styles
import ovh.fedox.puff.node.config.NodeConfig

class SetupView(val application: PuffApplication) : Model {

  data class SetupData(
    var natsHost: String = "",
    var natsPort: Int = 4222,
    var natsUsePassword: Boolean = false,
    var natsUsername: String? = null,
    var natsPassword: String? = null,
    var natsToken: String? = null,
    var nodeName: String = "puff-node",
    var nodeHost: String = "127.0.0.1",
    var maxMemory: Long = 1024,
  )

  private enum class Step(val prompt: String) {
    NATS_HOST("Please enter the NATS host:"),
    NATS_PORT("Please enter the NATS port:"),
    NATS_PASSWORD_OR_TOKEN("Authenticate with username/password? (select No to use a token)"),
    NATS_USERNAME("Please enter the NATS username:"),
    NATS_PASSWORD("Please enter the NATS password:"),
    NATS_TOKEN("Please enter the NATS token:"),
    NODE_NAME("Please enter the node name:"),
    NODE_HOST("Please enter the node host (IP address):"),
    MAX_MEMORY("Please enter the maximum memory for the node (in MB):"),
    DONE("Setup complete!");

    fun createModel(): Confirmable = when (this) {
      NATS_PASSWORD_OR_TOKEN    -> YesNoModel(prompt, false)
      NATS_PASSWORD, NATS_TOKEN -> TextInputModel(prompt, true)
      else                      -> TextInputModel(prompt)
    }
  }

  val setupData = SetupData()
  private var step: Step = Step.NATS_HOST
  private var currentModel: Confirmable = step.createModel()
  private var error: String? = null

  override fun init(): Command? {
    return currentModel.init()
  }

  override fun update(
    msg: Message?
  ): UpdateResult<out Model?>? {
    if (step == Step.DONE) return UpdateResult.from(this)

    val result = currentModel.update(msg)
    val modelCmd = result?.command()

    if (!currentModel.confirmed()) {
      return UpdateResult.from(this, modelCmd)
    }

    return handleConfirmed(modelCmd)
  }

  private fun handleConfirmed(modelCmd: Command?): UpdateResult<out Model?> {
    error = null

    val next: Step? = when (step) {
      Step.NATS_HOST              -> {
        val host = currentModel.value<String>().trim()
        if (host.isEmpty()) {
          error = "Host cannot be empty."
          null
        } else {
          setupData.natsHost = host
          Step.NATS_PORT
        }
      }

      Step.NATS_PORT              -> {
        val port = currentModel.value<String>().trim().toIntOrNull()
        if (port == null || port !in 1..65535) {
          error = "Please enter a valid port number (1-65535)."
          null
        } else {
          setupData.natsPort = port
          Step.NATS_PASSWORD_OR_TOKEN
        }
      }

      Step.NATS_PASSWORD_OR_TOKEN -> {
        val usePassword = currentModel.value<Boolean>()
        setupData.natsUsePassword = usePassword
        if (usePassword) Step.NATS_USERNAME else Step.NATS_TOKEN
      }

      Step.NATS_USERNAME          -> {
        val username = currentModel.value<String>().trim()
        if (username.isEmpty()) {
          error = "Username cannot be empty."
          null
        } else {
          setupData.natsUsername = username
          Step.NATS_PASSWORD
        }
      }

      Step.NATS_PASSWORD          -> {
        val password = currentModel.value<String>()
        if (password.isEmpty()) {
          error = "Password cannot be empty."
          null
        } else {
          setupData.natsPassword = password
          Step.NODE_NAME
        }
      }

      Step.NATS_TOKEN             -> {
        val token = currentModel.value<String>().trim()
        if (token.isEmpty()) {
          error = "Token cannot be empty."
          null
        } else {
          setupData.natsToken = token
          Step.NODE_NAME
        }
      }

      Step.NODE_NAME              -> {
        val nodeName = currentModel.value<String>().trim()
        if (nodeName.isEmpty()) {
          error = "Node name cannot be empty."
          null
        } else {
          setupData.nodeName = nodeName
          Step.NODE_HOST
        }
      }

      Step.NODE_HOST              -> {
        val nodeHost = currentModel.value<String>().trim()
        if (nodeHost.isEmpty()) {
          error = "Node host cannot be empty."
          null
        } else {
          setupData.nodeHost = nodeHost
          Step.MAX_MEMORY
        }
      }

      Step.MAX_MEMORY             -> {
        val maxMemory = currentModel.value<String>().trim().toLongOrNull()
        if (maxMemory == null || maxMemory <= 0) {
          error = "Please enter a valid positive integer for maximum memory."
          null
        } else {
          setupData.maxMemory = maxMemory
          Step.DONE
        }
      }

      Step.DONE                   -> Step.DONE
    }

    if (next == null) {
      currentModel = step.createModel()
      return UpdateResult.from(this, currentModel.init())
    }

    step = next
    if (step == Step.DONE) {
      val natsConfig = NatsConfig(
        host = setupData.natsHost,
        port = setupData.natsPort,
        usePassword = setupData.natsUsePassword,
        username = setupData.natsUsername,
        password = setupData.natsPassword,
        token = setupData.natsToken
      )

      application.configService.save("network.toml", "nats", natsConfig)

      val nodeConfig = NodeConfig(
        name = setupData.nodeName,
        host = setupData.nodeHost,
        maxMemory = setupData.maxMemory
      )

      application.configService.save("node.toml", "node", nodeConfig)

      application.configService.markSetupComplete()

      return UpdateResult.from(
        this,
        Command.sequence(
          { GoBackMessage() },
          {
            LoggingMessage(
              LocalDateTime.now(),
              LogLevel.INFO,
              "Successfully completed setup. Saved configuration..."
            )
          }
        )
      )
    }

    currentModel = step.createModel()
    return UpdateResult.from(this, currentModel.init())
  }

  override fun view(): String {
    val errorLine = error?.let { "\n${Styles.ERROR.render("!")} $it" } ?: ""
    return "${Styles.HEADER}\n\n${currentModel.view()}$errorLine"
  }
}