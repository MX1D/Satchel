package net.mx1d.satchel.gametest

import com.mojang.authlib.GameProfile
import io.netty.channel.embedded.EmbeddedChannel
import net.minecraft.core.component.DataComponents
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.Connection
import net.minecraft.network.protocol.PacketFlow
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.network.CommonListenerCookie
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.BundleContents
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.level.GameType
import net.minecraft.world.phys.Vec3
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.items.ModItems
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.storage.SatchelStorage
import net.mx1d.satchel.worn.WornSatchel
import java.util.UUID

fun GameTestHelper.join(profile: GameProfile = GameProfile(UUID.randomUUID(), "tester")): ServerPlayer =
    // the test is one block wide, drops next to it can land in a chunk that isn't loaded yet
    level.join(profile, absoluteVec(Vec3(0.5, 2.0, 0.5)))

fun ServerLevel.join(profile: GameProfile, pos: Vec3): ServerPlayer {
    val cookie = CommonListenerCookie.createInitial(profile, false)
    val player = ServerPlayer(server, this, profile, cookie.clientInformation())
    val connection = Connection(PacketFlow.SERVERBOUND)
    EmbeddedChannel(connection)
    server.playerList.placeNewPlayer(connection, player, cookie)
    // nothing can hurt a player who is still loading
    player.connection.handleAcceptPlayerLoad(ServerboundPlayerLoadedPacket())
    player.setGameMode(GameType.SURVIVAL)
    player.snapTo(pos.x, pos.y, pos.z)
    return player
}

fun ServerPlayer.leave() {
    drops().forEach { it.discard() }
    level().server.playerList.remove(this)
    drops().forEach { it.discard() }
}

fun satchel(tier: Tier = Tier.LEATHER, vararg items: ItemStack) = ItemStack(ModItems.SATCHELS.getValue(tier)).apply {
    set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items.toList()))
}

val ItemStack.storage get() = SatchelStorage(this, Tier.NETHERITE.slots)

fun ServerPlayer.wear(satchel: ItemStack) = WornSatchel.set(this, satchel)

fun ServerPlayer.openWorn(): SatchelMenu {
    WornSatchel.open(this)
    return containerMenu as SatchelMenu
}

fun ServerPlayer.openHeld(satchel: ItemStack): SatchelMenu {
    inventory.setSelectedItem(satchel)
    SatchelMenu.open(this, satchel, inventory.selectedSlot)
    return containerMenu as SatchelMenu
}

fun ServerPlayer.fillInventory(item: Item) {
    for (slot in 0 until inventory.nonEquipmentItems.size) inventory.setItem(slot, ItemStack(item, item.defaultMaxStackSize))
}

fun ServerPlayer.drops(): List<ItemEntity> = level().getEntitiesOfClass(ItemEntity::class.java, boundingBox.inflate(3.0))

fun ServerPlayer.dropAtFeet(stack: ItemStack) = ItemEntity(level(), x, y, z, stack).apply {
    setNoPickUpDelay()
    level().addFreshEntity(this)
}

fun AbstractContainerMenu.click(player: ServerPlayer, slot: Int, input: ContainerInput = ContainerInput.PICKUP, button: Int = 0) =
    clicked(slot, button, input, player)

// the menu slot that shows this inventory slot
fun SatchelMenu.playerSlot(inventorySlot: Int) = tier.slots + if (inventorySlot < 9) 27 + inventorySlot else inventorySlot - 9

// everything the player owns, with the contents of satchels and bundles and the drops around them
fun ServerPlayer.countItems(): Map<Item, Int> {
    val stacks = mutableListOf(containerMenu.carried, WornSatchel.get(this))
    stacks += (0 until inventory.containerSize).map { inventory.getItem(it) }
    stacks += drops().map { it.item }
    stacks += stacks.flatMap { it.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemCopyStream().toList() }
    stacks += stacks.flatMap { it.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY).itemCopies().toList() }
    return stacks.filter { !it.isEmpty }.groupingBy { it.item }.fold(0) { sum, stack -> sum + stack.count }
}
