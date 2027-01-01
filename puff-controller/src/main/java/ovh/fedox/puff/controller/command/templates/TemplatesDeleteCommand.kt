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

package ovh.fedox.puff.controller.command.templates

import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.message.GoBackMessage
import ovh.fedox.puff.console.tui.theme.Styles
import ovh.fedox.puff.console.tui.view.ConfirmationView
import ovh.fedox.puff.controller.template.TemplateService

class TemplatesDeleteCommand(val application: PuffApplication, val templateService: TemplateService) : Command {

  override val name: String
    get() = "delete"

  override val description: String
    get() = "Delete an existing template"

  override val usage: String
    get() = "templates delete <name>"

  override val minArgs: Int
    get() = 1

  override val maxArgs: Int
    get() = 1

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    val templateName = args[0]

    if (!templateService.templates.containsKey(templateName)) {
      log(LogLevel.ERROR, "Template '${Styles.ERROR.render(templateName)}' does not exist.")
      return
    }

    val confirmationView =
      ConfirmationView(
        "Do you really want to delete the template '$templateName'?", defaultValue = false,
        "This action cannot be undone!", onConfirm = {

          if (templateService.delete(templateName)) {
            log(LogLevel.INFO, "Template '${Styles.PRIMARY.render(templateName)}' deleted successfully.")
          } else {
            log(LogLevel.ERROR, "Failed to delete template '${Styles.ERROR.render(templateName)}'.")
          }

          application.sendMessage(GoBackMessage())
        }, onCancel = {
          log(LogLevel.INFO, "Deletion of template '${Styles.PRIMARY.render(templateName)}' cancelled.")
          application.sendMessage(GoBackMessage())
        })

    application.switchView(confirmationView)
  }
}