package net.mx1d.satchel.neoforge

import net.minecraft.client.Minecraft
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.client.SatchelKey
import net.mx1d.satchel.client.SatchelScreen
import net.mx1d.satchel.gui.ModMenus
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.client.event.ClientTickEvent
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent
import net.neoforged.neoforge.client.network.ClientPacketDistributor
import net.neoforged.neoforge.common.NeoForge

@Mod(value = Satchel.ID, dist = [Dist.CLIENT])
class SatchelNeoForgeClient(bus: IEventBus) {

    init {
        bus.addListener(::registerScreens)
        bus.addListener(::registerKeys)
        NeoForge.EVENT_BUS.addListener(::onTick)
    }

    private fun registerScreens(event: RegisterMenuScreensEvent) {
        ModMenus.SATCHELS.values.forEach { event.register(it, ::SatchelScreen) }
    }

    private fun registerKeys(event: RegisterKeyMappingsEvent) = event.register(SatchelKey.OPEN)

    private fun onTick(event: ClientTickEvent.Post) = SatchelKey.tick(Minecraft.getInstance()) { ClientPacketDistributor.sendToServer(it) }
}
