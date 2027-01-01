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

import com.williamcallahan.tui4j.compat.lipgloss.Style
import ovh.fedox.puff.common.log.LogLevel
import ovh.fedox.puff.console.PuffApplication
import ovh.fedox.puff.console.command.model.Command
import ovh.fedox.puff.console.tui.theme.Colors
import ovh.fedox.puff.console.tui.theme.Styles
import ovh.fedox.puff.controller.template.TemplateService

class TemplatesCommand(val application: PuffApplication, val templateService: TemplateService) : Command {

  override val name: String = "templates"
  override val aliases: List<String> = listOf("t", "template")
  override val description: String = "See a list of all templates or create a new one"
  override val usage: String = "templates"

  override val subcommands: List<Command>
    get() = listOf(TemplatesCreateCommand(templateService), TemplatesDeleteCommand(application, templateService))

  override fun execute(args: List<String>, log: (LogLevel, String) -> Unit) {
    val title = Style.newStyle()
      .foreground(Colors.PRIMARY)
      .bold(true)
      .render("Templates").plus(Styles.MUTED.render(" · ${templateService.templates.size} found"))

    val prefix = Style.newStyle()
      .foreground(Colors.GRAY)
      .render("~")

    log(LogLevel.INFO, title)
    templateService.templates.forEach { template ->
      log(LogLevel.INFO, "$prefix ${Style.newStyle().foreground(Colors.WHITE).render(template.key)}")
    }
  }
}