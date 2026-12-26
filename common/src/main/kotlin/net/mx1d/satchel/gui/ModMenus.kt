package net.mx1d.satchel.gui

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.inventory.MenuType
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.Tier

// one type per tier like vanilla's chests, that way the client knows the size without extra data
object ModMenus {
    val SATCHELS: Map<Tier, MenuType<SatchelMenu>> = Tier.entries.associateWith { tier ->
        Registry.register(BuiltInRegistries.MENU, Satchel.id(tier.id), Satchel.platform.menuType { id, inventory -> SatchelMenu(id, inventory, tier) })
    }

    fun register() {}
}
