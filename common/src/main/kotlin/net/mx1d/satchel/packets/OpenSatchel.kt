package net.mx1d.satchel.packets

import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.mx1d.satchel.Satchel

// asks the server to open the worn satchel, everything else goes through the menu
object OpenSatchel : CustomPacketPayload {
    val TYPE = CustomPacketPayload.Type<OpenSatchel>(Satchel.id("open"))
    val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, OpenSatchel> = StreamCodec.unit(this)

    override fun type() = TYPE
}
