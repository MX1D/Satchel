package net.mx1d.satchel.storage

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.SatchelItem
import net.mx1d.satchel.worn.WornSatchel

// an empty filter takes everything
data class AutoPickup(val enabled: Boolean, val filter: List<Item>) {

    fun accepts(stack: ItemStack) = enabled && (filter.isEmpty() || stack.item in filter)

    // replaces the clicked item, an empty hand clears it and the rest moves up
    fun withFilter(index: Int, item: Item?): AutoPickup {
        val items = filter.toMutableList()
        if (index < items.size) items.removeAt(index)
        if (item != null && item !in items) items.add(minOf(index, items.size), item)
        return copy(filter = items.take(FILTER_SIZE))
    }

    companion object {
        const val FILTER_SIZE = 9
        val OFF = AutoPickup(false, emptyList())

        val CODEC: Codec<AutoPickup> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.BOOL.fieldOf("enabled").forGetter(AutoPickup::enabled),
                BuiltInRegistries.ITEM.byNameCodec().sizeLimitedListOf(FILTER_SIZE).optionalFieldOf("filter", emptyList()).forGetter(AutoPickup::filter)
            ).apply(instance, ::AutoPickup)
        }

        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, AutoPickup> = StreamCodec.composite(
            ByteBufCodecs.BOOL, AutoPickup::enabled,
            ByteBufCodecs.registry(Registries.ITEM).apply(ByteBufCodecs.list(FILTER_SIZE)), AutoPickup::filter,
            ::AutoPickup
        )

        // the worn satchel goes first, what doesn't fit stays in the given stack
        @JvmStatic
        fun collect(player: Player, stack: ItemStack): Boolean {
            if (!Satchel.config.autoPickup) return false

            val before = stack.count
            for (satchel in listOf(WornSatchel.get(player)) + player.inventory) {
                val item = satchel.item as? SatchelItem ?: continue
                if (satchel.count == 1 && satchel.getOrDefault(ModComponents.AUTO_PICKUP, OFF).accepts(stack)) {
                    SatchelStorage(satchel, item.tier.slots).insert(stack)
                }
                if (stack.isEmpty) break
            }
            return stack.count < before
        }
    }
}
