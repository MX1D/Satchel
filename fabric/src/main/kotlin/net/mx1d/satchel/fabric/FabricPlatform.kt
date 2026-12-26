package net.mx1d.satchel.fabric

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate
import net.fabricmc.fabric.api.attachment.v1.AttachmentType
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import net.mx1d.satchel.Platform
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.worn.SatchelLook

object FabricPlatform : Platform {
    private val WORN: AttachmentType<ItemStack> = AttachmentRegistry.create(Satchel.id("worn")) {
        it.persistent(ItemStack.CODEC).copyOnDeath()
    }
    private val LOOK: AttachmentType<SatchelLook> = AttachmentRegistry.create(Satchel.id("look")) {
        it.syncWith(SatchelLook.STREAM_CODEC, AttachmentSyncPredicate.all())
    }

    override val configDir = FabricLoader.getInstance().configDir

    override fun getWorn(player: Player): ItemStack = player.getAttached(WORN) ?: ItemStack.EMPTY

    override fun setWorn(player: Player, satchel: ItemStack) {
        player.setAttached(WORN, satchel.takeIf { !it.isEmpty })
    }

    override fun getLook(player: Player): SatchelLook? = player.getAttached(LOOK)

    override fun setLook(player: Player, look: SatchelLook?) {
        player.setAttached(LOOK, look)
    }

    override fun dropOnDeath(player: ServerPlayer, item: ItemEntity) {
        player.level().addFreshEntity(item)
    }

    override fun <T : AbstractContainerMenu> menuType(factory: (Int, Inventory) -> T): MenuType<T> =
        MenuType({ id, inventory -> factory(id, inventory) }, FeatureFlagSet.of())
}
