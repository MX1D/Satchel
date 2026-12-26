package net.mx1d.satchel.gametest

import net.minecraft.core.BlockPos
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemStackTemplate
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.BundleContents
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.entity.HopperBlockEntity
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity
import net.mx1d.satchel.storage.SatchelStorage

object NestingTests {

    fun satchelsNeverNest(helper: GameTestHelper) {
        // made with commands, the game itself doesn't let these happen
        val bundle = ItemStack(Items.BUNDLE).apply { set(DataComponents.BUNDLE_CONTENTS, BundleContents(listOf(ItemStackTemplate.fromNonEmptyStack(satchel())))) }
        val chest = ItemStack(Items.CHEST).apply { set(DataComponents.CONTAINER, ItemContainerContents.fromItems(listOf(bundle))) }
        for (stack in listOf(satchel(), ItemStack(Items.SHULKER_BOX), bundle, chest)) {
            helper.assertFalse(SatchelStorage.canStore(stack), "$stack should not fit")
        }
        helper.assertTrue(SatchelStorage.canStore(ItemStack(Items.BUNDLE)), "an empty bundle should fit")

        val player = helper.join()
        player.wear(satchel())
        player.inventory.setItem(0, satchel())
        player.inventory.setItem(1, bundle)
        val menu = player.openWorn()
        for (slot in 0..1) {
            menu.click(player, menu.playerSlot(slot), ContainerInput.QUICK_MOVE)
            menu.click(player, 0, ContainerInput.SWAP, slot)
            menu.click(player, menu.playerSlot(slot))
            menu.click(player, 0)
            menu.click(player, menu.playerSlot(slot))
        }
        helper.assertTrue(menu.storageSlots.none { it.hasItem() }, "nothing should have moved into the satchel")
        player.leave()
        helper.succeed()
    }

    // a satchel in a shulker box could otherwise be carried around in chains
    fun hoppersDoNotNest(helper: GameTestHelper) {
        val box = BlockPos(0, 1, 0)
        helper.setBlock(box, Blocks.SHULKER_BOX)
        helper.setBlock(box.above(), Blocks.HOPPER)
        val hopper = helper.getBlockEntity(box.above(), HopperBlockEntity::class.java)
        hopper.setItem(0, satchel())
        hopper.setItem(1, ItemStack(Items.DIRT))
        helper.runAfterDelay(40) {
            val contents = helper.getBlockEntity(box, ShulkerBoxBlockEntity::class.java)
            helper.assertValueEqual(contents.getItem(0).item, Items.DIRT, "first item in the shulker box")
            helper.assertTrue(contents.getItem(1).isEmpty, "the satchel should not get in")
            helper.assertFalse(hopper.getItem(0).isEmpty, "the satchel should still be in the hopper")
            helper.succeed()
        }
    }

    fun bundlesDoNotNest(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(satchel())
        player.inventory.setItem(9, ItemStack(Items.BUNDLE))
        player.inventoryMenu.click(player, 46)
        player.inventoryMenu.click(player, 9)
        val bundle = player.inventory.getItem(9).takeIf { it.`is`(Items.BUNDLE) } ?: player.inventoryMenu.carried
        helper.assertTrue(bundle.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).isEmpty, "the satchel should not get into the bundle")
        player.leave()
        helper.succeed()
    }
}
