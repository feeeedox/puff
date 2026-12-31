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
  id("java")
  kotlin("jvm")
  kotlin("plugin.serialization")
}

group = "ovh.fedox"
version = "1.0.0"

repositories {
  mavenCentral()
}

dependencies {
  compileOnly(libs.kotlinxSerializationJson)
  compileOnly(libs.bundles.nightConfig)
  compileOnly(libs.nats)
  compileOnly(libs.tui4j)
}

tasks.test {
  useJUnitPlatform()
}
kotlin {
  jvmToolchain(25)
}