package net.mx1d.satchel.gui

import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.DataSlot
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.ModItems
import net.mx1d.satchel.items.SatchelItem
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.storage.AutoPickup
import net.mx1d.satchel.storage.SatchelStorage
import net.mx1d.satchel.worn.WornSatchel

// Bound to one stack in one place, the player's back or an inventory slot. Only the player who carries it can open it,
// and as soon as the stack is somewhere else the menu is no longer valid.
class SatchelMenu private constructor(id: Int, private val inventory: Inventory, val tier: Tier, private val satchel: ItemStack, place: Int)
    : AbstractContainerMenu(ModMenus.SATCHELS.getValue(tier), id) {

    private val storage = SatchelStorage(satchel, tier.slots)
    private val filterItems = SimpleContainer(AutoPickup.FILTER_SIZE)
    private val placeData = addDataSlot(DataSlot.standalone()).apply { set(place) }
    private val pickupData = addDataSlot(DataSlot.standalone())

    // the inventory slot the satchel is in, or WORN
    val place get() = placeData.get()
    val pickup get() = PickupState.entries[pickupData.get()]

    val storageSlots: List<Slot>
    val filterSlots: List<Slot>

    // client side, the slots are filled by the normal menu sync
    constructor(id: Int, inventory: Inventory, tier: Tier) : this(id, inventory, tier, ItemStack(ModItems.SATCHELS.getValue(tier)), WORN)

    init {
        storageSlots = (0 until tier.slots).map { addSlot(StorageSlot(storage, it, SLOTS_X + it % 9 * 18, STORAGE_Y + it / 9 * 18)) }

        val inventoryY = STORAGE_Y + tier.rows * 18 + 14
        for (i in 0 until 27) addSlot(PlayerSlot(9 + i, SLOTS_X + i % 9 * 18, inventoryY + i / 9 * 18))
        for (i in 0 until 9) addSlot(PlayerSlot(i, SLOTS_X + i * 18, inventoryY + 58))

        filterSlots = (0 until AutoPickup.FILTER_SIZE).map { addSlot(FilterSlot(filterItems, it, FILTER_X + it % 3 * 18, FILTER_Y + it / 3 * 18)) }
        if (!inventory.player.level().isClientSide) showAutoPickup()
    }

    private var autoPickup: AutoPickup
        get() = satchel.getOrDefault(ModComponents.AUTO_PICKUP, AutoPickup.OFF)
        set(value) {
            satchel.set(ModComponents.AUTO_PICKUP, value)
            showAutoPickup()
        }

    private fun showAutoPickup() {
        val state = when {
            !Satchel.config.autoPickup -> PickupState.DISABLED
            autoPickup.enabled -> PickupState.ON
            else -> PickupState.OFF
        }
        pickupData.set(state.ordinal)
        for (i in 0 until AutoPickup.FILTER_SIZE) {
            filterItems.setItem(i, autoPickup.filter.getOrNull(i)?.let(::ItemStack) ?: ItemStack.EMPTY)
        }
    }

    override fun stillValid(player: Player): Boolean {
        if (player.level().isClientSide) return true
        val found = if (place == WORN) WornSatchel.get(player) else inventory.getItem(place)
        return found === satchel && !satchel.isEmpty
    }

    override fun clicked(slotIndex: Int, button: Int, input: ContainerInput, player: Player) {
        // number keys and the offhand key would move the open satchel
        if (input == ContainerInput.SWAP && button == place) return

        val slot = slots.getOrNull(slotIndex)
        if (slot is FilterSlot) {
            if (input == ContainerInput.PICKUP && player is ServerPlayer) setFilter(slot.containerSlot, carried)
            return
        }
        super.clicked(slotIndex, button, input, player)
    }

    // only remembers the kind of item, the player keeps the item itself
    private fun setFilter(index: Int, stack: ItemStack) {
        autoPickup = autoPickup.withFilter(index, stack.item.takeIf { !stack.isEmpty })
    }

    override fun clickMenuButton(player: Player, button: Int): Boolean {
        when (button) {
            SORT_BUTTON -> storage.sort()
            DEPOSIT_BUTTON -> deposit()
            PICKUP_BUTTON -> autoPickup = autoPickup.copy(enabled = !autoPickup.enabled)
            else -> return false
        }
        return true
    }

    // moves everything the satchel already has some of, the hotbar stays as it is
    private fun deposit() {
        for (slot in 9 until Inventory.INVENTORY_SIZE) {
            val stack = inventory.getItem(slot)
            if (!stack.isEmpty && storage.holds(stack.item)) storage.insert(stack)
        }
        inventory.setChanged()
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        val slot = slots[index]
        if (!slot.hasItem()) return ItemStack.EMPTY

        val stack = slot.item
        val original = stack.copy()
        val playerStart = tier.slots
        val playerEnd = playerStart + Inventory.INVENTORY_SIZE
        val moved = if (index < playerStart) moveItemStackTo(stack, playerStart, playerEnd, true)
            else moveItemStackTo(stack, 0, playerStart, false)
        if (!moved) return ItemStack.EMPTY

        if (stack.isEmpty) slot.setByPlayer(ItemStack.EMPTY, original) else slot.setChanged()
        return original
    }

    enum class PickupState { OFF, ON, DISABLED }

    private class StorageSlot(container: Container, index: Int, x: Int, y: Int) : Slot(container, index, x, y) {
        override fun mayPlace(stack: ItemStack) = SatchelStorage.canStore(stack)
    }

    private inner class PlayerSlot(index: Int, x: Int, y: Int) : Slot(inventory, index, x, y) {
        override fun mayPickup(player: Player) = containerSlot != place
    }

    private class FilterSlot(container: Container, index: Int, x: Int, y: Int) : Slot(container, index, x, y) {
        override fun mayPlace(stack: ItemStack) = false
        override fun mayPickup(player: Player) = false
        override fun isFake() = true
    }

    companion object {
        const val WORN = -1

        const val SORT_BUTTON = 0
        const val DEPOSIT_BUTTON = 1
        const val PICKUP_BUTTON = 2

        const val SLOTS_X = 8
        const val STORAGE_Y = 20
        const val FILTER_X = -62
        const val FILTER_Y = 38

        fun open(player: ServerPlayer, satchel: ItemStack, place: Int) {
            val tier = (satchel.item as? SatchelItem)?.tier ?: return
            // only commands can stack satchels, splitting the stack would copy what's inside
            if (satchel.count != 1) return
            player.openMenu(SimpleMenuProvider({ id, inventory, _ -> SatchelMenu(id, inventory, tier, satchel, place) }, satchel.hoverName))
            WornSatchel.playSound(player)
        }
    }
}
