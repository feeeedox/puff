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

import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.UncheckedIOException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.Arrays
import java.util.Collections
import java.util.LinkedList
import java.util.Properties
import java.util.stream.Collectors
import java.util.stream.Stream
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.parsers.ParserConfigurationException
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.SAXException
import ovh.fedox.puff.common.log.LogLevel

class LibraryManager(workingDirectory: Path, val log: (LogLevel, String) -> Unit) {

  companion object {

    const val REPO_SONATYPE = "https://oss.sonatype.org/content/groups/public/"
    const val REPO_JITPACK = "https://jitpack.io/"
  }

  val saveDirectory: Path = workingDirectory.toAbsolutePath().resolve("libs")
  val repositories = LinkedHashSet<String>()

  private val globalIsolatedClassLoader = IsolatedClassLoader()
  private val isolatedLibraries = HashMap<String, IsolatedClassLoader>()
  var transitiveDependencyHelper: TransitiveDependencyHelper? = null

  init {
    addRepository("https://repo1.maven.org/maven2/")
    addRepository("https://repo.aikar.co/content/groups/aikar/")
  }

  fun addRepository(url: String) {
    val repo = if (url.endsWith("/")) url else "$url/"
    synchronized(repositories) {
      repositories.add(repo)
    }
  }

  fun loadRuntimeProperties() {
    val properties = Properties()
    val inputStream = javaClass.classLoader.getResourceAsStream("library-versions.properties")

    if (inputStream != null) {
      inputStream.use { properties.load(it) }

      properties.forEach { (key, version) ->
        val split = (key as String).split(":")
        if (split.size == 2) {
          val groupId = split[0]
          val artifactId = split[1]

          loadLibrary(groupId, artifactId, version as String)
        }
      }
      log(LogLevel.INFO, "Successfully loaded all runtime libraries.")
    } else {
      log(LogLevel.ERROR, "Could not find runtime-libraries.properties! Plugin functions might fail.")
    }
  }

  fun addToClasspath(file: Path) {
    this.globalIsolatedClassLoader.addPath(file)
  }

  private fun getIsolatedClassLoaderById(loaderId: String): IsolatedClassLoader? {
    return isolatedLibraries[loaderId]
  }

  fun getRepositories(): Collection<String> {
    val urls = synchronized(repositories) {
      LinkedList(repositories)
    }
    return Collections.unmodifiableList(urls)
  }

  fun addMavenLocal() {
    addRepository(
      Paths.get(System.getProperty("user.home"))
        .resolve(".m2/repository")
        .toUri()
        .toString()
    )
  }

  fun addSonatype() = addRepository(REPO_SONATYPE)

  fun addJitPack() = addRepository(REPO_JITPACK)

  fun resolveLibrary(library: Library): Collection<String> {
    val urls = LinkedHashSet(library.urls)
    val snapshot = library.isSnapshot

    for (repository in resolveRepositories(library)) {
      if (snapshot) {
        resolveSnapshot(repository, library)?.let { snapshotPath ->
          urls.add(repository + snapshotPath)
        }
      } else {
        urls.add(repository + library.path)
      }
    }
    return Collections.unmodifiableSet(urls)
  }

  fun resolveRepositories(library: Library): Collection<String> {
    return Stream.concat(library.repositories.stream(), getRepositories().stream())
      .collect(Collectors.toCollection { LinkedHashSet() })
  }

  protected open fun resolveSnapshot(repository: String, library: Library): String? {
    val mavenMetadata = if (repository.startsWith("file")) "maven-metadata-local.xml" else "maven-metadata.xml"
    val url = repository + library.partialPath + mavenMetadata

    return try {
      val connection = URL(url).openConnection().apply {
        connectTimeout = 5000
        readTimeout = 5000
        setRequestProperty(
          "User-Agent",
          "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/126.0.0.0 Safari/537.36"
        )
      }

      connection.getInputStream().use { inputStream ->
        getURLFromMetadata(inputStream, library)
      }
    } catch (ex: IOException) {
      log(LogLevel.ERROR, "Error occurred while resolving snapshot for library $library: ${ex.message}")
      when (ex) {
        is FileNotFoundException  -> log(LogLevel.ERROR, "File not found: $url")
        is SocketTimeoutException -> log(LogLevel.ERROR, "Connect timed out: $url")
        is UnknownHostException   -> log(LogLevel.ERROR, "Unknown host: $url")
        else                      -> log(LogLevel.ERROR, "IO error: ${ex.message}")
      }
      null
    }
  }

  protected open fun getURLFromMetadata(inputStream: InputStream, library: Library): String? {
    return try {
      val dbFactory = DocumentBuilderFactory.newInstance()
      val dBuilder = dbFactory.newDocumentBuilder()
      val doc = dBuilder.parse(inputStream)
      doc.documentElement.normalize()

      val nodes = doc.getElementsByTagName("snapshot")
      if (nodes.length == 0) return null

      val snapshot = nodes.item(0)
      if (snapshot.nodeType != Node.ELEMENT_NODE) return null

      extractVersionFromSnapshot(snapshot, library)
    } catch (ex: Exception) {
      when (ex) {
        is SAXException, is ParserConfigurationException -> {
          log(LogLevel.ERROR, "Error parsing maven-metadata.xml for library $library: ${ex.message}")
          null
        }

        else                                             -> throw ex
      }
    }
  }

  private fun extractVersionFromSnapshot(snapshot: Node, library: Library): String? {
    val element = snapshot as Element
    val localCopyNode = element.getElementsByTagName("localCopy").item(0)

    if (localCopyNode != null && localCopyNode.nodeType == Node.ELEMENT_NODE) {
      return Library.craftPath(library.partialPath, library.artifactId, library.version, library.classifier)
    }

    return extractVersionFromTimestamp(snapshot, library)
  }

  private fun extractVersionFromTimestamp(snapshot: Node, library: Library): String? {
    val element = snapshot as Element
    val timestampNode = element.getElementsByTagName("timestamp").item(0) ?: return null
    val buildNumberNode = element.getElementsByTagName("buildNumber").item(0) ?: return null

    return buildVersionString(timestampNode, buildNumberNode, library)
  }

  private fun buildVersionString(timestampNode: Node, buildNumberNode: Node, library: Library): String? {
    val timestamp = timestampNode.firstChild?.nodeValue ?: return null
    val buildNumber = buildNumberNode.firstChild?.nodeValue ?: return null

    var version = library.version
    if (version.endsWith("-SNAPSHOT")) {
      version = version.substring(0, version.length - "-SNAPSHOT".length)
    }

    version = "$version-$timestamp-$buildNumber"
    return Library.craftPath(library.partialPath, library.artifactId, version, library.classifier)
  }

  protected open fun downloadLibrary(url: String): ByteArray? {
    return try {
      val connection = URL(url).openConnection().apply {
        connectTimeout = 5000
        readTimeout = 5000
      }

      connection.getInputStream().use { input ->
        input.readBytes()
      }
    } catch (ex: IOException) {
      when (ex) {
        is SocketTimeoutException -> log(LogLevel.ERROR, "Download timed out: $url")
        else                      -> log(LogLevel.ERROR, "IO error: ${ex.message}")
      }
      null
    }
  }

  fun downloadLibrary(library: Library): Path {
    val file = saveDirectory.resolve(library.path)

    if (Files.exists(file)) {
      if (!library.isSnapshot) return file
      Files.delete(file)
    }

    val urls = resolveLibrary(library)
    if (urls.isEmpty()) {
      throw RuntimeException("Library '$library' couldn't be resolved, add a repository")
    }

    val md = if (library.hasChecksum()) {
      try {
        MessageDigest.getInstance("SHA-256")
      } catch (e: NoSuchAlgorithmException) {
        throw RuntimeException(e)
      }
    } else null

    val tmpFile = file.resolveSibling("${file.fileName}.tmp")
    tmpFile.toFile().deleteOnExit()

    try {
      Files.createDirectories(file.parent)
      var downloadedBytes: ByteArray? = null

      for (url in urls) {
        val bytes = downloadLibrary(url)
        if (bytes != null) {
          if (md == null || Arrays.equals(md.digest(bytes), library.checksum)) {
            downloadedBytes = bytes
            break
          }
          log(LogLevel.ERROR, "Invalid checksum for library '$library' from URL: $url")
        }
      }

      val finalBytes = downloadedBytes ?: throw RuntimeException("Failed to download library '$library'")
      Files.write(tmpFile, finalBytes)
      Files.move(tmpFile, file, StandardCopyOption.REPLACE_EXISTING)
      return file
    } catch (ioEx: IOException) {
      throw UncheckedIOException(ioEx)
    } finally {
      Files.deleteIfExists(tmpFile)
    }
  }

  protected fun resolveTransitiveLibraries(library: Library) {
    synchronized(this) {
      if (transitiveDependencyHelper == null) {
        transitiveDependencyHelper = TransitiveDependencyHelper(this, saveDirectory)
      }
    }

    transitiveDependencyHelper?.findTransitiveLibraries(library)?.forEach {
      loadLibrary(it, true)
    }
  }

  fun loadLibrary(groupId: String, artifactId: String, version: String) {
    loadLibrary(Library(groupId, artifactId, version, true), false)
  }

  fun loadLibrary(library: Library) = loadLibrary(library, false)

  private fun loadLibrary(library: Library, isTransitiveNow: Boolean) {
    log(LogLevel.INFO, "Loading library: $library (transitive: $isTransitiveNow)")
    val file = downloadLibrary(library)
    if (library.resolveTransitiveDependencies) {
      resolveTransitiveLibraries(library)
    }
    addToClasspath(file)
    log(LogLevel.INFO, "Library loaded: $library")
  }

  fun getResourceAsStream(path: String): InputStream? {
    return javaClass.classLoader.getResourceAsStream(path)
  }

  fun getLoadedUrls(): List<URL> = globalIsolatedClassLoader.urLs.toList()
}