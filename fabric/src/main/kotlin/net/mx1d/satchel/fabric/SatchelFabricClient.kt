package net.mx1d.satchel.fabric

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.gui.screens.MenuScreens
import net.mx1d.satchel.client.SatchelKey
import net.mx1d.satchel.client.SatchelScreen
import net.mx1d.satchel.gui.ModMenus

object SatchelFabricClient : ClientModInitializer {

    override fun onInitializeClient() {
        ModMenus.SATCHELS.values.forEach { MenuScreens.register(it, ::SatchelScreen) }
        KeyMappingHelper.registerKeyMapping(SatchelKey.OPEN)
        ClientTickEvents.END_CLIENT_TICK.register { client -> SatchelKey.tick(client, ClientPlayNetworking::send) }
    }
}
