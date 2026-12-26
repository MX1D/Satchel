package net.mx1d.satchel.neoforge

import net.minecraft.core.registries.Registries
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gametest.SatchelTests
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(Satchel.ID)
class SatchelNeoForgeTests(bus: IEventBus) {

    init {
        bus.addListener(::register)
    }

    private fun register(event: RegisterEvent) {
        if (event.registryKey == Registries.TEST_FUNCTION) SatchelTests.register()
    }
}
