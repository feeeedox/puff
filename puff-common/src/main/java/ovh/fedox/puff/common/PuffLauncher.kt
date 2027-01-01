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

package ovh.fedox.puff.common

import java.net.URL
import java.net.URLClassLoader
import java.nio.file.Path
import java.util.jar.JarFile
import ovh.fedox.puff.common.library.LibraryManager

object PuffLauncher {

  @JvmStatic
  fun main(args: Array<String>) {
    val workingDirectory = Path.of("").toAbsolutePath().normalize()
    val selfJar = PuffLauncher::class.java.protectionDomain.codeSource.location

    val targetMain = readTargetMain(selfJar)
      ?: error("Missing 'Puff-Main-Class' attribute in META-INF/MANIFEST.MF")

    val urls = mutableListOf<URL>(selfJar)

    val libraryManager = LibraryManager(workingDirectory) { level, message ->
      println("[$level] $message")
    }

    libraryManager.loadRuntimeProperties()
    urls.addAll(libraryManager.getLoadedUrls())

    val loader = URLClassLoader(
      urls.toTypedArray(),
      ClassLoader.getPlatformClassLoader()
    )

    Thread.currentThread().contextClassLoader = loader
    System.setProperty("puff.libs.loaded", "true")

    val mainClass = loader.loadClass(targetMain)
    val mainMethod = mainClass.getMethod("main", Array<String>::class.java)
    mainMethod.invoke(null, args)
  }

  private fun readTargetMain(selfJar: URL): String? {
    val file = Path.of(selfJar.toURI()).toFile()
    if (!file.isFile) return null
    return JarFile(file).use { jar ->
      jar.manifest?.mainAttributes?.getValue("Puff-Main-Class")
    }
  }
}