package net.mx1d.satchel.fabric

import net.fabricmc.api.ModInitializer
import net.mx1d.satchel.gametest.SatchelTests

object SatchelFabricTests : ModInitializer {
    override fun onInitialize() = SatchelTests.register()
}
