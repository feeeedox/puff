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

package ovh.fedox.puff.common.config

import com.electronwill.nightconfig.core.Config
import com.electronwill.nightconfig.core.file.FileConfig
import com.electronwill.nightconfig.core.io.WritingMode
import com.electronwill.nightconfig.core.serde.ObjectDeserializer
import com.electronwill.nightconfig.core.serde.ObjectSerializer
import com.electronwill.nightconfig.toml.TomlFormat
import java.nio.file.Files
import java.nio.file.Path
import kotlin.reflect.KClass

class ConfigService(workDirectory: Path) {

  val configDirectory: Path = workDirectory.resolve("config")

  private val configs = mutableMapOf<KClass<*>, Any>()

  private val serializer = ObjectSerializer.standard()
  private val deserializer = ObjectDeserializer.standard()

  fun initialize() {
    Files.createDirectories(configDirectory)
  }

  fun exists(fileName: String): Boolean {
    return Files.exists(configDirectory.resolve(fileName))
  }

  fun <T : Any> save(
    fileName: String,
    section: String? = null,
    config: T
  ) {
    initialize()

    FileConfig.builder(
      configDirectory.resolve(fileName),
      TomlFormat.instance()
    )
      .writingMode(WritingMode.REPLACE)
      .build()
      .use { file ->
        file.load()

        val serialized = file.createSubConfig()

        serializer.serializeFields(config, serialized)

        if (section == null) {
          file.clear()
          file.putAll(serialized)
        } else {
          file.set<Any>(section, serialized)
        }

        file.save()
      }

    configs[config::class] = config
  }

  fun <T : Any> load(
    fileName: String,
    section: String? = null,
    factory: () -> T
  ): T {
    initialize()

    val instance = factory()

    FileConfig.builder(
      configDirectory.resolve(fileName),
      TomlFormat.instance()
    )
      .writingMode(WritingMode.REPLACE)
      .build()
      .use { file ->
        file.load()

        val target: Config = if (section == null) {
          file
        } else {
          file.get<Config>(section) ?: file.createSubConfig().also {
            file.set<Any>(section, it)
          }
        }

        val defaults = target.createSubConfig()

        serializer.serializeFields(instance, defaults)

        target.addAll(defaults)

        deserializer.deserializeFields(target, instance)

        file.save()
      }

    configs[instance::class] = instance

    return instance
  }

  fun isFirstRun(): Boolean {
    val puffFile = configDirectory.resolve(".puff")
    return !Files.exists(puffFile)
  }

  fun markSetupComplete() {
    initialize()
    Files.writeString(configDirectory.resolve(".puff"), "")
  }

  fun <T : Any> get(type: KClass<T>): T {
    val config = configs[type]
      ?: error("Config ${type.simpleName} is not loaded")

    return type.java.cast(config)
  }

  inline fun <reified T : Any> get(): T {
    return get(T::class)
  }
}