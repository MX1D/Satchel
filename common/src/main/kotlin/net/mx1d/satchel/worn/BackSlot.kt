package net.mx1d.satchel.worn

import net.minecraft.resources.Identifier
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.SatchelItem

// sits above the offhand slot in the normal inventory
class BackSlot(player: Player) : Slot(BackContainer(player), 0, 77, 44) {

    override fun mayPlace(stack: ItemStack) = stack.item is SatchelItem

    // a creative client puts items straight into slots without asking mayPlace
    override fun setByPlayer(stack: ItemStack, previous: ItemStack) {
        if (stack.isEmpty || mayPlace(stack)) super.setByPlayer(stack, previous)
    }

    override fun getMaxStackSize() = 1

    override fun getNoItemIcon(): Identifier = ICON

    companion object {
        private val ICON = Satchel.id("container/slot/satchel")
    }
}

class BackContainer(private val player: Player) : Container {
    override fun getContainerSize() = 1
    override fun isEmpty() = getItem(0).isEmpty
    override fun getItem(slot: Int): ItemStack = WornSatchel.get(player)
    override fun setItem(slot: Int, stack: ItemStack) = WornSatchel.set(player, stack)
    override fun removeItem(slot: Int, amount: Int): ItemStack = if (amount > 0) removeItemNoUpdate(slot) else ItemStack.EMPTY
    override fun removeItemNoUpdate(slot: Int): ItemStack = getItem(slot).also { clearContent() }
    override fun setChanged() {}
    override fun stillValid(player: Player) = true
    override fun clearContent() = setItem(0, ItemStack.EMPTY)
}
