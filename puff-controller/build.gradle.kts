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

import java.nio.file.Files
import java.nio.file.StandardCopyOption

plugins {
  application
  id("java")
  kotlin("jvm")
  id("core-convention")
  alias(libs.plugins.shadow)
}

group = "ovh.fedox"
version = "1.0.0"

repositories {
  mavenCentral()
}

dependencies {
  implementation(projects.puffCommon)
  implementation(projects.puffConsole)

  "runtimeDownload"(libs.nats)
  "runtimeDownload"(libs.kotlinxSerializationJson)
  "runtimeDownload"(libs.tui4j)

  compileOnly(libs.nats)
  compileOnly(libs.kotlinxSerializationJson)
  compileOnly(libs.tui4j)
  implementation(libs.bundles.nightConfig)
}

tasks.test {
  useJUnitPlatform()
}
kotlin {
  jvmToolchain(25)
}

tasks.jar {
  enabled = false
}

tasks.startScripts {
  dependsOn(tasks.shadowJar)
}

tasks.distTar {
  dependsOn(tasks.shadowJar)
}

tasks.distZip {
  dependsOn(tasks.shadowJar)
}

tasks.shadowJar {
  archiveClassifier.set("")

  mergeServiceFiles()

  manifest {
    attributes(
      "Main-Class" to "ovh.fedox.puff.common.PuffLauncher",
      "Puff-Main-Class" to "ovh.fedox.puff.controller.Controller"
    )
  }

  dependsOn(tasks.named("generateLibraryVersions"))

  finalizedBy(deployTesting)
}


application {
  mainClass.set("ovh.fedox.puff.common.PuffLauncher")
}

val deployTesting by tasks.registering {
  dependsOn(tasks.shadowJar)
  doLast {
    val dest = file("/mnt/externe_ssd/Development/projects/puff/testing/controller")
    val jarFile = tasks.shadowJar.flatMap { it.archiveFile }.get().asFile
    val finalFile = dest.resolve("puff-controller-${project.version}.jar")
    val tempFile = dest.resolve("puff-controller-${project.version}.jar.new")

    copy {
      from(jarFile)
      into(dest)
      rename { "puff-controller-${project.version}.jar.new" }
    }

    Files.move(
      tempFile.toPath(),
      finalFile.toPath(),
      StandardCopyOption.ATOMIC_MOVE
    )
  }
}

tasks.jar {
  manifest {
    attributes(
      "Implementation-Version" to project.version
    )
  }
}