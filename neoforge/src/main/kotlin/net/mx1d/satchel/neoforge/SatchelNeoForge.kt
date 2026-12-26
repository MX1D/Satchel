package net.mx1d.satchel.neoforge

import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.CreativeModeTabs
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gui.ModMenus
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.ModItems
import net.mx1d.satchel.packets.OpenSatchel
import net.mx1d.satchel.worn.WornSatchel
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent
import net.neoforged.neoforge.registries.RegisterEvent

@Mod(Satchel.ID)
class SatchelNeoForge(bus: IEventBus) {

    init {
        Satchel.start(NeoForgePlatform)
        NeoForgePlatform.ATTACHMENTS.register(bus)
        bus.addListener(::register)
        bus.addListener(::fillCreativeTab)
        bus.addListener(::registerPackets)
    }

    // registries are only open during their own event, so that's when the common objects get loaded
    private fun register(event: RegisterEvent) = when (event.registryKey) {
        Registries.DATA_COMPONENT_TYPE -> ModComponents.register()
        Registries.ITEM -> ModItems.register()
        Registries.MENU -> ModMenus.register()
        else -> {}
    }

    private fun fillCreativeTab(event: BuildCreativeModeTabContentsEvent) {
        if (event.tabKey == CreativeModeTabs.TOOLS_AND_UTILITIES) ModItems.SATCHELS.values.forEach { event.accept(it) }
    }

    private fun registerPackets(event: RegisterPayloadHandlersEvent) {
        event.registrar("1").playToServer(OpenSatchel.TYPE, OpenSatchel.STREAM_CODEC) { _, context ->
            (context.player() as? ServerPlayer)?.let(WornSatchel::open)
        }
    }
}
