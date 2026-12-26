package net.mx1d.satchel.gametest

import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.ProblemReporter
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.level.GameType
import net.minecraft.world.level.Level
import net.minecraft.world.level.gamerules.GameRules
import net.minecraft.world.level.portal.TeleportTransition
import net.minecraft.world.level.storage.TagValueInput
import net.minecraft.world.phys.Vec3
import net.mx1d.satchel.Config
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.worn.SatchelLook
import net.mx1d.satchel.worn.WornSatchel

object WornTests {
    private val ServerPlayer.worn get() = WornSatchel.get(this)
    private fun fullSatchel() = satchel(Tier.COPPER, ItemStack(Items.DIAMOND, 5), ItemStack(Items.APPLE, 7))

    fun wornFromHandAndInventory(helper: GameTestHelper) {
        val player = helper.join()
        val first = fullSatchel()
        val second = satchel(Tier.IRON)
        val menu = player.inventoryMenu
        val backSlot = InventoryMenu.SHIELD_SLOT + 1

        player.inventory.setSelectedItem(first)
        player.isShiftKeyDown = true
        player.gameMode.useItem(player, helper.level, first, InteractionHand.MAIN_HAND)
        helper.assertTrue(player.worn === first && player.mainHandItem.isEmpty, "the satchel should be on the back")
        player.inventory.setSelectedItem(second)
        player.gameMode.useItem(player, helper.level, second, InteractionHand.MAIN_HAND)
        helper.assertTrue(player.worn === second && player.mainHandItem === first, "they should swap places")
        player.isShiftKeyDown = false
        player.gameMode.useItem(player, helper.level, first, InteractionHand.MAIN_HAND)
        helper.assertTrue((player.containerMenu as? SatchelMenu)?.tier == Tier.COPPER, "the held satchel should open")
        player.closeContainer()

        menu.click(player, backSlot, ContainerInput.QUICK_MOVE)
        helper.assertTrue(player.worn.isEmpty, "shift-click should take it off")
        menu.click(player, InventoryMenu.USE_ROW_SLOT_START, ContainerInput.QUICK_MOVE)
        helper.assertValueEqual(player.worn.storage.getItem(0).count, 5, "diamonds in the worn satchel")
        player.inventory.setItem(20, ItemStack(Items.DIRT))
        menu.click(player, 20)
        menu.click(player, backSlot)
        helper.assertTrue(menu.carried.`is`(Items.DIRT), "only satchels go on the back")
        player.leave()
        helper.succeed()
    }

    fun creativeSlotOnlyTakesSatchels(helper: GameTestHelper) {
        val player = helper.join()
        val slot = InventoryMenu.SHIELD_SLOT + 1
        player.connection.handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket(slot, satchel()))
        helper.assertTrue(player.worn.isEmpty, "survival players can't create a satchel")

        player.setGameMode(GameType.CREATIVE)
        player.connection.handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket(slot, ItemStack(Items.DIRT)))
        helper.assertTrue(player.worn.isEmpty, "dirt should be refused")
        player.connection.handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket(slot + 1, satchel()))
        player.connection.handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket(slot, fullSatchel()))
        helper.assertValueEqual(player.worn.storage.getItem(1).count, 7, "apples in the worn satchel")
        player.connection.handleSetCreativeModeSlot(ServerboundSetCreativeModeSlotPacket(slot, ItemStack.EMPTY))
        helper.assertTrue(player.worn.isEmpty, "creative players can take it off")
        player.leave()
        helper.succeed()
    }

    fun othersOnlySeeTheLook(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(fullSatchel().apply { set(DataComponents.DYED_COLOR, DyedItemColor(0x3366CC)) })
        WornSatchel.updateLook(player)
        helper.assertTrue(Satchel.platform.getLook(player) == SatchelLook(Tier.COPPER, 0x3366CC or (0xFF shl 24)), "others should see a blue copper satchel, got ${Satchel.platform.getLook(player)}")
        player.wear(ItemStack.EMPTY)
        WornSatchel.updateLook(player)
        helper.assertTrue(Satchel.platform.getLook(player) == null, "the look should be gone with the satchel")
        player.leave()
        helper.succeed()
    }

    fun deathDropsItOnce(helper: GameTestHelper) {
        for (worn in listOf(true, false)) {
            val player = helper.join()
            player.fillInventory(Items.COBBLESTONE)
            val menu = if (worn) player.apply { wear(fullSatchel()) }.openWorn() else player.openHeld(fullSatchel())
            menu.click(player, 0)
            helper.assertTrue(menu.carried.`is`(Items.DIAMOND), "the diamonds should be on the cursor")

            val before = player.countItems()
            player.kill(helper.level)
            helper.assertTrue(player.worn.isEmpty, "nothing should be left on the back")
            helper.assertValueEqual(player.countItems(), before, "items after dying")
            val respawned = helper.level.server.playerList.respawn(player, false, Entity.RemovalReason.KILLED)
            helper.assertTrue(respawned.worn.isEmpty, "nothing should come back after respawning")
            player.drops().forEach { it.discard() }
            respawned.leave()
        }
        helper.succeed()
    }

    fun keepInventoryKeepsIt(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(fullSatchel())
        player.openWorn().click(player, 0)

        val server = helper.level.server
        val rules = helper.level.gameRules
        rules.set(GameRules.KEEP_INVENTORY, true, server)
        val respawned = try {
            player.kill(helper.level)
            helper.assertTrue(player.drops().isEmpty(), "nothing should drop")
            server.playerList.respawn(player, false, Entity.RemovalReason.KILLED)
        } finally {
            rules.set(GameRules.KEEP_INVENTORY, false, server)
        }
        helper.assertValueEqual(respawned.worn.storage.getItem(1).count, 7, "apples in the worn satchel")
        helper.assertValueEqual(respawned.inventory.countItem(Items.DIAMOND), 5, "diamonds from the cursor")
        respawned.leave()
        helper.succeed()
    }

    fun configKeepsItOnDeath(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(fullSatchel())
        player.inventory.setItem(0, ItemStack(Items.DIRT))
        Satchel.config = Config(keepOnDeath = true)
        try {
            player.kill(helper.level)
        } finally {
            Satchel.config = Config()
        }
        helper.assertTrue(player.drops().single().item.`is`(Items.DIRT), "only the dirt should drop")
        player.drops().forEach { it.discard() }
        val respawned = helper.level.server.playerList.respawn(player, false, Entity.RemovalReason.KILLED)
        helper.assertValueEqual(respawned.worn.storage.getItem(0).count, 5, "diamonds in the worn satchel")
        respawned.leave()
        helper.succeed()
    }

    fun survivesARelog(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(fullSatchel())
        // leaves with the diamonds still on the cursor
        player.openWorn().click(player, 0)
        val server = helper.level.server
        server.playerList.remove(player)

        val saved = server.playerList.loadPlayerData(player.nameAndId()).orElseThrow()
        val rejoined = helper.join(player.gameProfile)
        rejoined.load(TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), saved))
        helper.assertTrue(rejoined.worn.item == fullSatchel().item, "the satchel should still be worn")
        helper.assertValueEqual(rejoined.worn.storage.getItem(1).count, 7, "apples in the worn satchel")
        helper.assertTrue(rejoined.countItems()[Items.DIAMOND] == 5, "the diamonds should be in the inventory or on the ground")
        rejoined.leave()
        helper.succeed()
    }

    fun survivesADimensionChange(helper: GameTestHelper) {
        val player = helper.join()
        val server = helper.level.server
        val nether = server.getLevel(Level.NETHER) ?: return helper.fail("the test server has no nether")
        player.wear(fullSatchel())
        player.openWorn().click(player, 0)

        // leaving the end creates a new player, a portal moves the old one
        val returned = server.playerList.respawn(player, true, Entity.RemovalReason.CHANGED_DIMENSION)
        helper.assertValueEqual(returned.worn.storage.getItem(1).count, 7, "apples after the end")
        helper.assertValueEqual(returned.inventory.countItem(Items.DIAMOND), 5, "diamonds from the cursor")
        val moved = returned.teleport(TeleportTransition(nether, Vec3(0.5, 100.0, 0.5), Vec3.ZERO, 0f, 0f, TeleportTransition.DO_NOTHING))
            ?: return helper.fail("the player should be in the nether")
        helper.assertValueEqual(moved.worn.storage.getItem(1).count, 7, "apples in the nether")
        moved.leave()
        helper.succeed()
    }

    fun clearReachesTheBack(helper: GameTestHelper) {
        val player = helper.join()
        player.wear(fullSatchel())
        val grid = player.inventoryMenu.craftSlots
        helper.assertValueEqual(player.inventory.clearOrCountMatchingItems({ true }, true, 0, grid), 1, "counted items")
        helper.assertFalse(player.worn.isEmpty, "counting should not remove anything")
        helper.assertValueEqual(player.inventory.clearOrCountMatchingItems({ true }, false, -1, grid), 1, "removed items")
        helper.assertTrue(player.worn.isEmpty, "the back should be empty")
        player.leave()
        helper.succeed()
    }

    fun destroyedSatchelSpills(helper: GameTestHelper) {
        val player = helper.join()
        val item = player.dropAtFeet(fullSatchel())
        item.hurtServer(helper.level, helper.level.damageSources().inFire(), 100f)
        helper.assertTrue(item.isRemoved, "the satchel should burn")
        val drops = player.drops().filter { it !== item }.associate { it.item.item to it.item.count }
        helper.assertValueEqual(drops, mapOf(Items.DIAMOND to 5, Items.APPLE to 7), "spilled items")
        player.leave()
        helper.succeed()
    }
}
