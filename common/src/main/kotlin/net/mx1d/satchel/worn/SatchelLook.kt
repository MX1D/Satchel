package net.mx1d.satchel.worn

import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import net.mx1d.satchel.items.SatchelItem
import net.mx1d.satchel.items.Tier

// all that other players get to know about a worn satchel, what's inside stays private
data class SatchelLook(val tier: Tier, val color: Int) {

    companion object {
        val STREAM_CODEC: StreamCodec<ByteBuf, SatchelLook> = StreamCodec.composite(
            Tier.STREAM_CODEC, SatchelLook::tier,
            ByteBufCodecs.INT, SatchelLook::color,
            ::SatchelLook
        )

        fun of(satchel: ItemStack): SatchelLook? {
            val item = satchel.item as? SatchelItem ?: return null
            return SatchelLook(item.tier, DyedItemColor.getOrDefault(satchel, DyedItemColor.LEATHER_COLOR))
        }
    }
}
