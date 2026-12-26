package net.mx1d.satchel.neoforge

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
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.worn.SatchelLook
import net.neoforged.fml.loading.FMLPaths
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.nio.file.Path
import java.util.function.Supplier

object NeoForgePlatform : Platform {
    val ATTACHMENTS: DeferredRegister<AttachmentType<*>> = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Satchel.ID)

    private val WORN = ATTACHMENTS.register("worn", Supplier {
        AttachmentType.builder(Supplier { ItemStack.EMPTY }).serialize(ItemStack.MAP_CODEC) { !it.isEmpty }.copyOnDeath().build()
    })
    // the default is required but never used, a player without a satchel has no look
    private val LOOK = ATTACHMENTS.register("look", Supplier {
        AttachmentType.builder(Supplier { SatchelLook(Tier.LEATHER, 0) }).sync(SatchelLook.STREAM_CODEC).build()
    })

    override val configDir: Path = FMLPaths.CONFIGDIR.get()

    override fun getWorn(player: Player): ItemStack = player.getExistingDataOrNull(WORN) ?: ItemStack.EMPTY

    override fun setWorn(player: Player, satchel: ItemStack) {
        if (satchel.isEmpty) player.removeData(WORN) else player.setData(WORN, satchel)
    }

    override fun getLook(player: Player): SatchelLook? = player.getExistingDataOrNull(LOOK)

    override fun setLook(player: Player, look: SatchelLook?) {
        if (look == null) player.removeData(LOOK) else player.setData(LOOK, look)
    }

    // collected for LivingDropsEvent, NeoForge spawns them afterwards
    override fun dropOnDeath(player: ServerPlayer, item: ItemEntity) {
        player.captureDrops()?.add(item) ?: player.level().addFreshEntity(item)
    }

    override fun <T : AbstractContainerMenu> menuType(factory: (Int, Inventory) -> T): MenuType<T> =
        MenuType({ id, inventory -> factory(id, inventory) }, FeatureFlagSet.of())
}
