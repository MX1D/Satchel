package net.mx1d.satchel.items

import net.minecraft.ChatFormatting
import net.minecraft.core.component.DataComponents
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUtils
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.level.Level
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.storage.AutoPickup
import net.mx1d.satchel.worn.WornSatchel
import java.util.function.Consumer

class SatchelItem(val tier: Tier, properties: Properties) : Item(properties) {

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        if (player !is ServerPlayer) return InteractionResult.SUCCESS

        if (player.isSecondaryUseActive) {
            WornSatchel.swapWithHand(player, hand)
        } else {
            val slot = if (hand == InteractionHand.MAIN_HAND) player.inventory.selectedSlot else Inventory.SLOT_OFFHAND
            SatchelMenu.open(player, player.getItemInHand(hand), slot)
        }
        return InteractionResult.SUCCESS
    }

    // asked by shulker boxes, bundles and the satchels themselves
    @Suppress("OVERRIDE_DEPRECATION")
    override fun canFitInsideContainerItems() = false

    // burned or blown up, the items inside fall out like from a shulker box
    @Suppress("OVERRIDE_DEPRECATION")
    override fun onDestroyed(entity: ItemEntity) {
        val contents = entity.item.set(DataComponents.CONTAINER, ItemContainerContents.EMPTY) ?: return
        ItemUtils.onContainerDestroyed(entity, contents.nonEmptyItemCopyStream())
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay, lines: Consumer<Component>, flag: TooltipFlag) {
        val used = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().count()
        lines.accept(Component.translatable("item.satchel.slots", used, tier.slots).withStyle(ChatFormatting.GRAY))
        if (stack.getOrDefault(ModComponents.AUTO_PICKUP, AutoPickup.OFF).enabled) {
            lines.accept(Component.translatable("item.satchel.auto_pickup").withStyle(ChatFormatting.GREEN))
        }
    }
}
