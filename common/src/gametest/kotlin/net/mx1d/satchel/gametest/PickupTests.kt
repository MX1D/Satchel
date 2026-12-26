package net.mx1d.satchel.gametest

import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.mx1d.satchel.Config
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.SatchelItem
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.storage.AutoPickup

object PickupTests {

    fun pickupFollowsTheFilter(helper: GameTestHelper) {
        val player = helper.join()
        val worn = satchel().apply { set(ModComponents.AUTO_PICKUP, AutoPickup(true, listOf(Items.DIAMOND))) }
        val carried = satchel().apply { set(ModComponents.AUTO_PICKUP, AutoPickup(true, listOf(Items.APPLE))) }
        val off = satchel().apply { set(ModComponents.AUTO_PICKUP, AutoPickup(false, listOf(Items.EGG))) }
        player.wear(worn)
        player.inventory.setItem(8, carried)
        player.inventory.setItem(9, off)

        listOf(Items.DIAMOND, Items.APPLE, Items.EGG).forEach { player.dropAtFeet(ItemStack(it, 6)).playerTouch(player) }
        helper.assertValueEqual(worn.storage.countItem(Items.DIAMOND), 6, "diamonds in the worn satchel")
        helper.assertValueEqual(carried.storage.countItem(Items.APPLE), 6, "apples in the carried satchel")
        helper.assertTrue(off.storage.isEmpty, "a satchel that is switched off should stay empty")
        helper.assertValueEqual(player.inventory.countItem(Items.EGG), 6, "eggs in the inventory")
        helper.assertTrue(player.drops().isEmpty(), "everything should be picked up")

        Satchel.config = Config(autoPickup = false)
        try {
            player.dropAtFeet(ItemStack(Items.DIAMOND, 2)).playerTouch(player)
        } finally {
            Satchel.config = Config()
        }
        helper.assertValueEqual(player.inventory.countItem(Items.DIAMOND), 2, "diamonds in the inventory with auto-pickup disabled")
        player.leave()
        helper.succeed()
    }

    fun pickupIntoAnOpenSatchel(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(satchel(Tier.LEATHER, ItemStack(Items.DIRT, 10)).apply { set(ModComponents.AUTO_PICKUP, AutoPickup(true, emptyList())) })
        val menu = player.openWorn()
        menu.click(player, 0)
        player.dropAtFeet(ItemStack(Items.DIRT, 5)).playerTouch(player)
        helper.assertValueEqual(menu.storageSlots[0].item.count, 5, "dirt that was picked up")
        menu.click(player, 0)
        helper.assertValueEqual(menu.storageSlots[0].item.count, 15, "dirt after putting the rest back")

        // satchels on the ground still go into the inventory
        player.dropAtFeet(satchel(Tier.IRON)).playerTouch(player)
        helper.assertTrue(player.inventory.getItem(0).item is SatchelItem, "the satchel should be in the inventory")
        player.leave()
        helper.succeed()
    }

    fun pickupLeavesTheRest(helper: GameTestHelper) {
        val player = helper.join()
        player.fillInventory(Items.COBBLESTONE)
        val full = Array(Tier.LEATHER.slots) { ItemStack(Items.DIRT, if (it == 0) 60 else 64) }
        val worn = satchel(Tier.LEATHER, *full).apply { set(ModComponents.AUTO_PICKUP, AutoPickup(true, emptyList())) }
        player.wear(worn)

        val item = player.dropAtFeet(ItemStack(Items.DIRT, 10))
        item.playerTouch(player)
        helper.assertValueEqual(worn.storage.countItem(Items.DIRT), 64 * Tier.LEATHER.slots, "dirt in the satchel")
        helper.assertValueEqual(item.item.count, 6, "dirt on the ground")
        item.playerTouch(player)
        helper.assertFalse(item.isRemoved, "the rest should stay on the ground")
        helper.assertValueEqual(item.item.count, 6, "dirt on the ground after a second try")
        player.leave()
        helper.succeed()
    }
}
