package net.mx1d.satchel.gametest

import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.HashedStack
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.storage.AutoPickup
import net.mx1d.satchel.worn.WornSatchel
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps
import kotlin.random.Random

object MenuTests {

    fun openSatchelStaysInPlace(helper: GameTestHelper) {
        val player = helper.join()
        player.inventory.setSelectedSlot(3)
        val satchel = satchel(Tier.LEATHER, ItemStack(Items.DIAMOND, 5))
        val menu = player.openHeld(satchel)
        val own = menu.playerSlot(3)

        menu.click(player, own)
        menu.click(player, own, ContainerInput.QUICK_MOVE)
        menu.click(player, own, ContainerInput.THROW, 1)
        // number keys over another slot, over a satchel slot and over the satchel itself
        menu.click(player, menu.playerSlot(20), ContainerInput.SWAP, 3)
        menu.click(player, 5, ContainerInput.SWAP, 3)
        menu.click(player, own, ContainerInput.SWAP, 7)
        menu.click(player, own, ContainerInput.SWAP, 40)

        helper.assertTrue(player.inventory.getItem(3) === satchel, "the satchel should not have moved")
        helper.assertTrue(menu.carried.isEmpty && player.drops().isEmpty(), "nothing should be on the cursor or on the ground")
        helper.assertTrue(menu.stillValid(player), "the menu should still be open")

        player.inventory.setItem(3, ItemStack.EMPTY)
        player.inventory.setItem(40, satchel)
        SatchelMenu.open(player, satchel, 40)
        player.containerMenu.click(player, 5, ContainerInput.SWAP, 40)
        player.containerMenu.click(player, (player.containerMenu as SatchelMenu).playerSlot(20), ContainerInput.SWAP, 40)
        helper.assertTrue(player.inventory.getItem(40) === satchel, "the offhand key should not move it either")
        player.leave()
        helper.succeed()
    }

    fun droppingClosesTheMenu(helper: GameTestHelper) {
        val player = helper.join()
        val satchel = satchel(Tier.LEATHER, ItemStack(Items.DIAMOND, 5), ItemStack(Items.APPLE, 7))
        val menu = player.openHeld(satchel)
        menu.click(player, 1)
        val before = player.countItems()

        // a cheating client can drop the item in the hand while a screen is open
        player.drop(true)
        val slot = menu.playerSlot(9)
        for (packet in listOf(slot, 0)) {
            player.connection.handleContainerClick(ServerboundContainerClickPacket(
                menu.containerId, menu.stateId, packet.toShort(), 0, ContainerInput.PICKUP, Int2ObjectMaps.emptyMap(), HashedStack.EMPTY
            ))
        }
        helper.assertValueEqual(player.countItems(), before, "items after clicking in a satchel that is gone")
        player.tick()
        helper.assertTrue(player.containerMenu is InventoryMenu, "the menu should be closed")
        helper.assertValueEqual(player.countItems(), before, "items after closing")
        helper.assertValueEqual(player.drops().single().item.storage.getItem(0).count, 5, "diamonds in the dropped satchel")
        player.leave()
        helper.succeed()
    }

    // vanilla never stacks them, but commands can
    fun stackedSatchelsStayShut(helper: GameTestHelper) {
        val player = helper.join()
        val stack = satchel().apply {
            set(DataComponents.MAX_STACK_SIZE, 16)
            set(ModComponents.AUTO_PICKUP, AutoPickup(true, emptyList()))
            count = 2
        }
        player.inventory.setSelectedItem(stack)
        SatchelMenu.open(player, stack, player.inventory.selectedSlot)
        helper.assertTrue(player.containerMenu is InventoryMenu, "a stack of satchels should not open")
        player.dropAtFeet(ItemStack(Items.DIRT, 5)).playerTouch(player)
        helper.assertValueEqual(player.inventory.countItem(Items.DIRT), 5, "dirt in the inventory")
        player.leave()
        helper.succeed()
    }

    fun secondPlayerCannotShare(helper: GameTestHelper) {
        val first = helper.join()
        val second = helper.join()
        val satchel = satchel(Tier.LEATHER, ItemStack(Items.DIAMOND, 5))
        val menu = first.openHeld(satchel)

        // the very same stack ends up with someone else within one tick
        first.inventory.setSelectedItem(ItemStack.EMPTY)
        second.wear(satchel)
        val other = second.openWorn()
        helper.assertFalse(menu.stillValid(first), "the first menu should be invalid")
        helper.assertTrue(other.stillValid(second), "the second menu should work")
        first.tick()
        helper.assertTrue(first.containerMenu is InventoryMenu, "the first menu should be closed")
        other.click(second, 0, ContainerInput.QUICK_MOVE)
        helper.assertValueEqual(second.inventory.countItem(Items.DIAMOND), 5, "diamonds")
        helper.assertTrue(satchel.storage.isEmpty, "the satchel should be empty")

        // nobody else can look into a worn satchel
        helper.assertFalse(other.stillValid(first), "only the player who wears it can use it")
        first.leave()
        second.leave()
        helper.succeed()
    }

    fun buttonsSortAndDeposit(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(satchel(Tier.LEATHER, ItemStack(Items.EGG, 10), ItemStack.EMPTY, ItemStack(Items.DIRT, 40), ItemStack(Items.EGG, 10)))
        player.inventory.setItem(0, ItemStack(Items.DIRT, 7))
        player.inventory.setItem(12, ItemStack(Items.DIRT, 50))
        player.inventory.setItem(13, ItemStack(Items.APPLE, 3))
        val menu = player.openWorn()

        helper.assertFalse(menu.clickMenuButton(player, 99), "unknown buttons should be ignored")
        menu.clickMenuButton(player, SatchelMenu.DEPOSIT_BUTTON)
        helper.assertTrue(player.inventory.getItem(12).isEmpty, "the dirt should be deposited")
        helper.assertValueEqual(player.inventory.getItem(0).count, 7, "dirt in the hotbar")
        helper.assertValueEqual(player.inventory.getItem(13).count, 3, "apples in the inventory")

        menu.clickMenuButton(player, SatchelMenu.SORT_BUTTON)
        val stacks = menu.storageSlots.map { it.item }.takeWhile { !it.isEmpty }.map { it.item to it.count }
        helper.assertValueEqual(stacks, listOf(Items.DIRT to 64, Items.DIRT to 26, Items.EGG to 16, Items.EGG to 4), "sorted stacks")
        player.leave()
        helper.succeed()
    }

    fun filterTakesNoItems(helper: GameTestHelper) {
        val player = helper.join()
        val satchel = satchel()
        player.wear(satchel)
        player.inventory.setItem(9, ItemStack(Items.DIAMOND, 5))
        val menu = player.openWorn()
        val filter = menu.filterSlots.map { it.index }

        menu.click(player, menu.playerSlot(9))
        menu.click(player, filter[4])
        menu.click(player, filter[5])
        helper.assertValueEqual(menu.carried.count, 5, "diamonds on the cursor")
        helper.assertTrue(satchel.get(ModComponents.AUTO_PICKUP) == AutoPickup(false, listOf(Items.DIAMOND)), "the filter should remember diamonds once")

        menu.click(player, menu.playerSlot(9))
        menu.click(player, filter[0], ContainerInput.QUICK_MOVE)
        menu.click(player, filter[0], ContainerInput.SWAP, 0)
        menu.click(player, filter[0], ContainerInput.THROW, 1)
        helper.assertTrue(player.countItems()[Items.DIAMOND] == 5, "the player should still have every diamond")
        menu.click(player, filter[0])
        menu.clickMenuButton(player, SatchelMenu.PICKUP_BUTTON)
        helper.assertTrue(satchel.get(ModComponents.AUTO_PICKUP) == AutoPickup(true, emptyList()), "the filter should be empty again")
        player.leave()
        helper.succeed()
    }

    // clicks around like mad, whatever happens the amount of every item has to stay the same
    fun randomClicksConserveItems(helper: GameTestHelper) {
        val items = listOf(Items.DIRT, Items.APPLE, Items.EGG, Items.ENDER_PEARL, Items.BUNDLE, Items.DIAMOND_SWORD)
        repeat(20) { seed ->
            val random = Random(seed)
            fun randomStack() = items.random(random).let { if (random.nextInt(3) == 0) ItemStack.EMPTY else ItemStack(it, random.nextInt(it.defaultMaxStackSize) + 1) }

            val tier = Tier.entries.random(random)
            val player = helper.join()
            for (slot in 0 until 36) player.inventory.setItem(slot, randomStack())
            player.inventory.setItem(random.nextInt(36), satchel())
            val open = satchel(tier, *Array(tier.slots) { randomStack() })
            val worn = random.nextBoolean()
            if (worn) player.wear(open)
            val openMenu = { if (worn) player.openWorn() else player.openHeld(open) }

            var menu = openMenu()
            val before = player.countItems()
            repeat(400) { step ->
                val action = menu.randomClick(player, random)
                if (random.nextInt(40) == 0) {
                    player.closeContainer()
                    menu = openMenu()
                }
                helper.assertValueEqual(player.countItems(), before, "items after $action, seed $seed, step $step")
                helper.assertTrue(menu.stillValid(player), "the menu should stay open after $action, seed $seed, step $step")
            }
            player.leave()
        }
        helper.succeed()
    }

    private fun SatchelMenu.randomClick(player: ServerPlayer, random: Random): String {
        val slot = random.nextInt(slots.size)
        val button = random.nextInt(2)
        val input = ContainerInput.entries.filter { it != ContainerInput.CLONE }.random(random)
        when (input) {
            ContainerInput.QUICK_CRAFT -> {
                clicked(-999, AbstractContainerMenu.getQuickcraftMask(0, button), input, player)
                repeat(random.nextInt(1, 6)) { clicked(random.nextInt(slots.size), AbstractContainerMenu.getQuickcraftMask(1, button), input, player) }
                clicked(-999, AbstractContainerMenu.getQuickcraftMask(2, button), input, player)
            }
            ContainerInput.SWAP -> clicked(slot, (0..8).plus(40).random(random), input, player)
            ContainerInput.PICKUP -> clicked(if (random.nextInt(30) == 0) -999 else slot, button, input, player)
            else -> clicked(slot, button, input, player)
        }
        if (random.nextInt(20) == 0) clickMenuButton(player, random.nextInt(2))
        return "$input on slot $slot"
    }
}
