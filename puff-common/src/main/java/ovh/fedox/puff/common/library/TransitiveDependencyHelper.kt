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

import java.lang.reflect.Method
import java.nio.file.Path
import java.util.Collections
import java.util.stream.Stream

class TransitiveDependencyHelper(
  private val libraryManager: LibraryManager,
  saveDirectory: Path
) {

  private val transitiveDependencyCollectorObject: Any
  private val resolveTransitiveDependenciesMethod: Method
  private val artifactGetGroupIdMethod: Method
  private val artifactGetArtifactIdMethod: Method
  private val artifactGetVersionMethod: Method
  private val artifactGetBaseVersionMethod: Method
  private val artifactGetClassifierMethod: Method

  init {
    val classLoader = IsolatedClassLoader()
    val resolver = Library("com.alessiodp.libby.maven.resolver", "libby-maven-resolver", "1.0.1").apply {
      setChecksumFromBase64("EmsSUwjtqSeYTt8WEw7LPI/5Yz8bWSxf23XcdLEM7dk=")
      setRepository("https://repo.alessiodp.com/releases")
    }

    classLoader.addPath(libraryManager.downloadLibrary(resolver))

    try {
      val collectorClass =
        classLoader.loadClass("com.alessiodp.libby.maven.resolver.TransitiveDependencyCollector")
      val artifactClass = classLoader.loadClass("org.eclipse.aether.artifact.Artifact")

      val constructor = collectorClass.getConstructor(Path::class.java).apply {
        isAccessible = true
      }

      this.transitiveDependencyCollectorObject = constructor.newInstance(saveDirectory)

      this.resolveTransitiveDependenciesMethod = collectorClass.getMethod(
        "findTransitiveDependencies",
        String::class.java, String::class.java, String::class.java, String::class.java, Stream::class.java
      ).apply { isAccessible = true }

      this.artifactGetGroupIdMethod = artifactClass.getMethod("getGroupId")
      this.artifactGetArtifactIdMethod = artifactClass.getMethod("getArtifactId")
      this.artifactGetVersionMethod = artifactClass.getMethod("getVersion")
      this.artifactGetBaseVersionMethod = artifactClass.getMethod("getBaseVersion")
      this.artifactGetClassifierMethod = artifactClass.getMethod("getClassifier")
    } catch (e: Exception) {
      throw RuntimeException("Failed to initialize TransitiveDependencyHelper via reflection", e)
    }
  }

  fun findTransitiveLibraries(library: Library): Collection<Library> {
    val globalRepositories = libraryManager.getRepositories()
    val libraryRepositories = library.repositories

    if (globalRepositories.isEmpty() && libraryRepositories.isEmpty()) {
      throw IllegalArgumentException("No repositories have been added before resolving transitive dependencies")
    }

    val repositories = libraryManager.resolveRepositories(library).stream()

    return try {
      val results = resolveTransitiveDependenciesMethod.invoke(
        transitiveDependencyCollectorObject,
        library.groupId,
        library.artifactId,
        library.version,
        library.classifier,
        repositories
      ) as Collection<*>

      val transitiveLibraries = mutableListOf<Library>()

      for (resolved in results) {
        val resolvedEntry = resolved as Map.Entry<*, *>
        val artifact = resolvedEntry.key!!
        var repository = resolvedEntry.value as String?

        val groupId = artifactGetGroupIdMethod.invoke(artifact) as String
        val artifactId = artifactGetArtifactIdMethod.invoke(artifact) as String
        val baseVersion = artifactGetBaseVersionMethod.invoke(artifact) as String
        val classifier = artifactGetClassifierMethod.invoke(artifact) as String?

        if (library.groupId != groupId || library.artifactId != artifactId) {
          val lib = Library(groupId, artifactId, baseVersion).apply {
            loaderId = library.loaderId
            if (!classifier.isNullOrEmpty()) {
              library.classifier = classifier
            }
          }

          if (repository != null) {
            if (!repository.endsWith("/")) {
              repository += "/"
            }
            val version = artifactGetVersionMethod.invoke(artifact) as String
            val partialPath = Library.craftPartialPath(artifactId, groupId, baseVersion)
            val path = Library.craftPath(partialPath, artifactId, version, classifier)
            library.setUrl(repository + path)
          } else {
            library.repositories.forEach { lib.setRepository(it) }
          }
          transitiveLibraries.add(lib)
        }
      }
      Collections.unmodifiableCollection(transitiveLibraries)
    } catch (ex: Exception) {
      throw RuntimeException("Error while resolving transitive dependencies for ${library.artifactId}", ex)
    }
  }
}