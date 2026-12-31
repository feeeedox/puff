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

plugins {
  application
  id("java")
  kotlin("jvm")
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
  implementation(libs.kotlinxSerializationJson)
  implementation(libs.bundles.nightConfig)
  implementation(libs.nats)
  implementation(libs.tui4j)
  testImplementation(kotlin("test"))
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
    attributes["Main-Class"] = "ovh.fedox.puff.node.Node"
  }

  finalizedBy(deployTesting)
}


application {
  mainClass.set("ovh.fedox.puff.node.Node")
}

val deployTesting by tasks.registering(Copy::class) {
  dependsOn(tasks.shadowJar)
  from(tasks.shadowJar.flatMap { it.archiveFile })
  into("/mnt/externe_ssd/Development/projects/puff/testing/node")
  rename { "puff-node-${project.version}.jar" }
}

tasks.jar {
  manifest {
    attributes(
      "Implementation-Version" to project.version
    )
  }
}