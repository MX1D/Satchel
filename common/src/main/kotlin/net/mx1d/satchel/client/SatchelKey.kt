package net.mx1d.satchel.client

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.mx1d.satchel.packets.OpenSatchel
import net.mx1d.satchel.worn.WornSatchel

object SatchelKey {
    val OPEN = KeyMapping("key.satchel.open", InputConstants.KEY_B, KeyMapping.Category.INVENTORY)

    // called every client tick, only the loaders know how to send a packet
    fun tick(client: Minecraft, send: (OpenSatchel) -> Unit) {
        while (OPEN.consumeClick()) {
            if (client.player?.let { WornSatchel.get(it).isEmpty } == false) send(OpenSatchel)
        }
    }
}
