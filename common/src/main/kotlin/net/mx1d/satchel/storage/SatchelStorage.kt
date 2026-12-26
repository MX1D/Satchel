package net.mx1d.satchel.storage

import net.minecraft.core.component.DataComponents
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents

// The items of one satchel. The component on the stack is the only real copy: every change is written to it at once,
// and it is read again when something else wrote to it, like auto-pickup into an open satchel.
class SatchelStorage(private val satchel: ItemStack, private val size: Int) : Container {
    private var saved: ItemContainerContents? = null
    private var loaded = mutableListOf<ItemStack>()

    private val items: MutableList<ItemStack>
        get() {
            val contents = satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)
            if (contents !== saved) {
                loaded = contents.itemCopies().toList().toMutableList()
                while (loaded.size < size) loaded.add(ItemStack.EMPTY)
                saved = contents
            }
            return loaded
        }

    // whatever doesn't fit stays in the given stack
    fun insert(stack: ItemStack) {
        if (satchel.isEmpty || !canStore(stack)) return
        val items = items
        val before = stack.count
        fill(items, stack)
        if (stack.count != before) setChanged()
    }

    private fun fill(items: MutableList<ItemStack>, stack: ItemStack) {
        for (slot in 0 until size) {
            val target = items[slot]
            if (stack.isEmpty) return
            if (target.isEmpty || !ItemStack.isSameItemSameComponents(target, stack)) continue
            val moved = minOf(stack.count, target.maxStackSize - target.count)
            if (moved > 0) {
                target.grow(moved)
                stack.shrink(moved)
            }
        }
        for (slot in 0 until size) {
            if (stack.isEmpty) return
            if (items[slot].isEmpty) items[slot] = stack.split(stack.maxStackSize)
        }
    }

    fun sort() {
        val items = items
        val sorted = items.take(size).filter { !it.isEmpty }
            .sortedWith(compareBy({ Item.getId(it.item) }, { it.hoverName.string }, { -it.count }))
        for (slot in 0 until size) items[slot] = ItemStack.EMPTY
        sorted.forEach { fill(items, it) }
        setChanged()
    }

    fun holds(item: Item) = items.any { it.`is`(item) }

    override fun getContainerSize() = size
    override fun isEmpty() = items.all { it.isEmpty }
    override fun getItem(slot: Int): ItemStack = items[slot]

    override fun setItem(slot: Int, stack: ItemStack) {
        items[slot] = stack
        setChanged()
    }

    override fun removeItem(slot: Int, amount: Int): ItemStack {
        val removed = items[slot].split(amount)
        if (!removed.isEmpty) setChanged()
        return removed
    }

    override fun removeItemNoUpdate(slot: Int): ItemStack = items.set(slot, ItemStack.EMPTY).also { setChanged() }

    override fun setChanged() {
        if (satchel.isEmpty) return
        // always called after reading, so loaded is up to date
        saved = ItemContainerContents.fromItems(loaded)
        satchel.set(DataComponents.CONTAINER, saved)
    }

    override fun canPlaceItem(slot: Int, stack: ItemStack) = canStore(stack)
    override fun stillValid(player: Player) = !satchel.isEmpty

    override fun clearContent() {
        items.replaceAll { ItemStack.EMPTY }
        setChanged()
    }

    companion object {
        // satchels and shulker boxes say no themselves, the rest is for containers of other mods and items made with commands
        fun canStore(stack: ItemStack): Boolean {
            if (!stack.item.canFitInsideContainerItems()) return false
            return listOfNotNull(stack.get(DataComponents.CONTAINER), stack.get(DataComponents.BUNDLE_CONTENTS))
                .all { contents -> contents.itemCopies().allMatch { canStore(it) } }
        }
    }
}
