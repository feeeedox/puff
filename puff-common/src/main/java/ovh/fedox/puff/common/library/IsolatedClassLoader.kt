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

package ovh.fedox.puff.common.library

import java.io.IOException
import java.io.InputStream
import java.net.MalformedURLException
import java.net.URL
import java.net.URLClassLoader
import java.nio.file.Path

internal class IsolatedClassLoader(vararg urls: URL) : URLClassLoader(
  urls,
  getSystemClassLoader().parent
) {

  companion object {
    init {
      registerAsParallelCapable()
    }
  }

  fun addPath(path: Path) {
    try {
      addURL(path.toUri().toURL())
    } catch (ex: MalformedURLException) {
      throw IllegalArgumentException(ex)
    }
  }

  override fun addURL(url: URL) {
    super.addURL(url)
  }

  @Throws(IOException::class, ClassFormatError::class)
  fun defineClass(name: String, classBytes: InputStream): Class<*> {
    val bytes = classBytes.use { it.readBytes() }
    return defineClass(name, bytes, 0, bytes.size)
  }
}