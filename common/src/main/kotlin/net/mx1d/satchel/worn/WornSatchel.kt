package net.mx1d.satchel.worn

import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.ContainerHelper
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gui.SatchelMenu
import java.util.function.Predicate

object WornSatchel {

    @JvmStatic
    fun get(player: Player): ItemStack = Satchel.platform.getWorn(player)

    fun set(player: Player, satchel: ItemStack) = Satchel.platform.setWorn(player, satchel)

    fun swapWithHand(player: ServerPlayer, hand: InteractionHand) {
        val worn = get(player)
        set(player, player.getItemInHand(hand))
        player.setItemInHand(hand, worn)
        playSound(player)
    }

    // asked for by the client's key
    fun open(player: ServerPlayer) {
        if (!player.isAlive || player.isSpectator || player.containerMenu !== player.inventoryMenu) return
        SatchelMenu.open(player, get(player), SatchelMenu.WORN)
    }

    // runs every tick like vanilla's own equipment check, so it doesn't matter how the satchel got there or who dyed it
    @JvmStatic
    fun updateLook(player: ServerPlayer) {
        val look = SatchelLook.of(get(player))
        if (look != Satchel.platform.getLook(player)) Satchel.platform.setLook(player, look)
    }

    // only called when the rest of the inventory drops too
    @JvmStatic
    fun drop(player: ServerPlayer) {
        if (Satchel.config.keepOnDeath) return
        val satchel = get(player)
        set(player, ItemStack.EMPTY)
        if (EnchantmentHelper.has(satchel, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) return
        player.createItemStackToDrop(satchel, true, false)?.let { Satchel.platform.dropOnDeath(player, it) }
    }

    @JvmStatic
    fun clearOrCount(player: Player, predicate: Predicate<ItemStack>, amount: Int, countingOnly: Boolean): Int {
        val satchel = get(player)
        val count = ContainerHelper.clearOrCountMatchingItems(satchel, predicate, amount, countingOnly)
        if (satchel.isEmpty) set(player, ItemStack.EMPTY)
        return count
    }

    fun playSound(player: ServerPlayer) =
        player.level().playSound(null, player.x, player.y, player.z, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 1f, 1f)
}
