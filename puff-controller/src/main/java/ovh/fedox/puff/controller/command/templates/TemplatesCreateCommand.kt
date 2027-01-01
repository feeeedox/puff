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
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.theme.Styles
import ovh.fedox.puff.controller.template.TemplateService

class TemplatesCreateCommand(val templateService: TemplateService) : Command {

  override val name: String
    get() = "create"

  override val description: String
    get() = "Create a new template"

  override val usage: String
    get() = "templates create <name>"

  override val minArgs: Int
    get() = 1

  override val maxArgs: Int
    get() = 1

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    val templateName = args[0]

    if (templateService.create(templateName)) {
      log(LogLevel.INFO, "Template '${Styles.PRIMARY.render(templateName)}' created successfully.")
    } else {
      log(LogLevel.ERROR, "Template '${Styles.ERROR.render(templateName)}' already exists.")
    }
  }
}