package net.mx1d.satchel

import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

object Satchel {
    const val ID = "satchel"
    val LOGGER: Logger = LoggerFactory.getLogger("Satchel")

    lateinit var platform: Platform
        private set
    lateinit var config: Config

    // the first thing both loaders call
    fun start(platform: Platform) {
        this.platform = platform
        config = Config.load(platform.configDir.resolve("satchel.json"))
    }

    fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(ID, path)
}
