package net.mx1d.satchel

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.mx1d.satchel.worn.SatchelLook
import java.nio.file.Path

// everything the common code can't do without a loader
interface Platform {
    val configDir: Path

    // saved with the player and kept when they respawn, but never sent to other players
    fun getWorn(player: Player): ItemStack
    fun setWorn(player: Player, satchel: ItemStack)

    // sent to everyone who can see the player
    fun getLook(player: Player): SatchelLook?
    fun setLook(player: Player, look: SatchelLook?)

    // so that mods which collect the drops of a player find this one too
    fun dropOnDeath(player: ServerPlayer, item: ItemEntity)

    fun <T : AbstractContainerMenu> menuType(factory: (Int, Inventory) -> T): MenuType<T>
}
