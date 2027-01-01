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

rootProject.name = "puff"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
  includeBuild("puff-build-logic")
  repositories {
    gradlePluginPortal()
    mavenCentral()
    maven("https://jitpack.io")
  }
  plugins {
    kotlin("kapt")
    kotlin("jvm") version "2.4.21"
    kotlin("plugin.serialization") version "2.4.21"
  }
}

dependencyResolutionManagement {
  repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
  repositories {
    mavenCentral()
    maven("https://jitpack.io")
  }
}

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include("puff-common")
include("puff-controller")
include("puff-node")

include("puff-console")