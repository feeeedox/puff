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

import java.util.Base64

class Library(
  var groupId: String,
  var artifactId: String,
  var version: String,
  var resolveTransitiveDependencies: Boolean = false,
  urls: List<String>? = null,
  repositories: List<String>? = null,
  var classifier: String? = null,
  var checksum: ByteArray? = null,
  var loaderId: String? = null
) {

  val urls: MutableList<String> = urls?.toMutableList() ?: mutableListOf()
  val repositories: MutableList<String> = repositories?.toMutableList() ?: mutableListOf()

  val partialPath: String
    get() = craftPartialPath(artifactId, groupId, version)

  val path: String
    get() = craftPath(partialPath, artifactId, version, classifier)

  companion object {

    fun craftPartialPath(artifactId: String, groupId: String, version: String): String {
      return "${groupId.replace('.', '/')}/$artifactId/$version/"
    }

    fun craftPath(partialPath: String, artifactId: String, version: String, classifier: String?): String {
      val base = "$partialPath$artifactId-$version"
      val suffix = if (!classifier.isNullOrEmpty()) "-$classifier" else ""
      return "$base$suffix.jar"
    }
  }

  fun hasChecksum(): Boolean = checksum != null

  val isSnapshot: Boolean
    get() = version.endsWith("-SNAPSHOT")

  fun setUrl(url: String) {
    urls.add(url)
  }

  fun setChecksumFromBase64(checksumBase64: String?) {
    checksumBase64?.let {
      this.checksum = Base64.getDecoder().decode(it)
    }
  }

  fun setChecksum(hexString: String?) {
    hexString?.let {
      val len = it.length
      val data = ByteArray(len / 2)
      for (i in 0 until len step 2) {
        data[i / 2] = ((Character.digit(it[i], 16) shl 4) +
          Character.digit(it[i + 1], 16)).toByte()
      }
      this.checksum = data
    }
  }

  fun setRepository(url: String) {
    val formattedUrl = if (url.endsWith("/")) url else "$url/"
    repositories.add(formattedUrl)
  }

  fun setRepository(repo: Any) {
    when (repo) {
      is String  -> setRepository(repo)
      is List<*> -> repo.forEach { item ->
        if (item is String) setRepository(item)
      }

      else       -> throw IllegalArgumentException("Unsupported repository type: ${repo::class.java.name}")
    }
  }

  fun hasClassifier(): Boolean = !classifier.isNullOrEmpty()

  override fun toString(): String {
    return "$groupId:$artifactId:$version" + (if (hasClassifier()) ":$classifier" else "")
  }

  override fun hashCode(): Int = toString().hashCode()

  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is Library) return false
    return toString() == other.toString()
  }
}