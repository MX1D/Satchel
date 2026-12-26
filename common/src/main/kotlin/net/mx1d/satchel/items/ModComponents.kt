package net.mx1d.satchel.items

import net.minecraft.core.Registry
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.BuiltInRegistries
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.storage.AutoPickup

// the items inside are in vanilla's own container component, like in a shulker box
object ModComponents {
    val AUTO_PICKUP: DataComponentType<AutoPickup> = Registry.register(
        BuiltInRegistries.DATA_COMPONENT_TYPE,
        Satchel.id("auto_pickup"),
        DataComponentType.builder<AutoPickup>().persistent(AutoPickup.CODEC).networkSynchronized(AutoPickup.STREAM_CODEC).build()
    )

    fun register() {}
}
