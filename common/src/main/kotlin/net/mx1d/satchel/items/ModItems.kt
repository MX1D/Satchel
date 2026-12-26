package net.mx1d.satchel.items

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import net.mx1d.satchel.Satchel

object ModItems {
    val SATCHELS: Map<Tier, SatchelItem> = Tier.entries.associateWith(::register)

    fun register() {}

    private fun register(tier: Tier): SatchelItem {
        val key = ResourceKey.create(Registries.ITEM, Satchel.id(tier.id))
        val properties = Item.Properties().setId(key).stacksTo(1)
        if (tier == Tier.NETHERITE) properties.fireResistant()
        return Registry.register(BuiltInRegistries.ITEM, key, SatchelItem(tier, properties))
    }
}
