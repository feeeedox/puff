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

package ovh.fedox.puff.controller.template

import java.nio.file.Path
import java.util.concurrent.ConcurrentHashMap
import kotlin.io.path.createDirectories

class TemplateService(val workDirectory: Path) {

  val templatesDirectory: Path = workDirectory.resolve("templates")
  val everyProxyTemplate: Path = templatesDirectory.resolve("every_proxy")
  val everyServerTemplate: Path = templatesDirectory.resolve("every_server")

  val templates: ConcurrentHashMap<String, Path> = ConcurrentHashMap()

  fun initialize() {
    everyProxyTemplate.createDirectories()
    everyServerTemplate.createDirectories()

    templates["every_proxy"] = everyProxyTemplate
    templates["every_server"] = everyServerTemplate

    templatesDirectory.toFile().listFiles()?.forEach { file ->
      if (file.isDirectory) {
        templates[file.name] = file.toPath()
      }
    }
  }

  fun registerTemplate(name: String, path: Path) {
    templates[name] = path
  }

  fun create(name: String): Boolean {
    if (templates.containsKey(name)) {
      return false
    }

    templatesDirectory.resolve(name).createDirectories()
    registerTemplate(name, templatesDirectory.resolve(name))
    return true
  }

  fun all(): List<String> {
    return templates.keys().toList()
  }

  fun delete(templateName: String): Boolean {
    val templatePath = templates[templateName] ?: return false

    templatePath.toFile().deleteRecursively()
    templates.remove(templateName)
    return true
  }
}