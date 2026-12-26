package net.mx1d.satchel

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.mojang.serialization.Codec
import com.mojang.serialization.JsonOps
import com.mojang.serialization.codecs.RecordCodecBuilder
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

// only the server's file matters
data class Config(val autoPickup: Boolean = true, val keepOnDeath: Boolean = false) {

    companion object {
        private val DEFAULTS = Config()
        private val CODEC: Codec<Config> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.BOOL.optionalFieldOf("auto_pickup", DEFAULTS.autoPickup).forGetter(Config::autoPickup),
                Codec.BOOL.optionalFieldOf("keep_on_death", DEFAULTS.keepOnDeath).forGetter(Config::keepOnDeath)
            ).apply(instance, ::Config)
        }

        fun load(file: Path): Config {
            try {
                if (file.exists()) return CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(file.readText())).getOrThrow()

                // optional fields are left out when they have their default value, so the file is written by hand
                val json = mapOf("auto_pickup" to DEFAULTS.autoPickup, "keep_on_death" to DEFAULTS.keepOnDeath)
                file.createParentDirectories().writeText(GsonBuilder().setPrettyPrinting().create().toJson(json) + "\n")
            } catch (e: Exception) {
                Satchel.LOGGER.warn("Could not read {}, using the default settings: {}", file, e.message)
            }
            return DEFAULTS
        }
    }
}
