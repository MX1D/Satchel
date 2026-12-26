package net.mx1d.satchel.storage

import net.minecraft.SharedConstants
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.registries.VanillaRegistries
import net.minecraft.server.Bootstrap
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ItemContainerContents
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SatchelStorageTest {
    // the storage only cares about the component, so any item can stand in for a satchel
    private val satchel = ItemStack(Items.PAPER)
    private val storage = SatchelStorage(satchel, 18)

    private val saved get() = satchel.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).itemCopies().toList()

    @Test
    fun `every change is saved to the stack at once`() {
        storage.setItem(3, ItemStack(Items.DIRT, 10))
        assertEquals(10, saved[3].count)
        storage.removeItem(3, 4)
        assertEquals(6, saved[3].count)
        storage.removeItemNoUpdate(3)
        assertTrue(saved.isEmpty())
    }

    @Test
    fun `two views of one satchel always agree`() {
        val other = SatchelStorage(satchel, 18)
        storage.setItem(0, ItemStack(Items.DIRT, 10))
        assertEquals(10, other.getItem(0).count)
        other.insert(ItemStack(Items.DIRT, 5))
        assertEquals(15, storage.getItem(0).count)
        storage.removeItem(0, 15)
        assertTrue(other.isEmpty)
    }

    @Test
    fun `insert fills stacks first and leaves the rest`() {
        storage.setItem(1, ItemStack(Items.DIRT, 60))
        val stack = ItemStack(Items.DIRT, 10)
        storage.insert(stack)
        assertTrue(stack.isEmpty)
        assertEquals(64, storage.getItem(1).count)
        assertEquals(6, storage.getItem(0).count)

        for (slot in 0 until 18) storage.setItem(slot, ItemStack(Items.EGG, 15))
        val eggs = ItemStack(Items.EGG, 16)
        storage.insert(eggs)
        assertTrue(eggs.isEmpty)
        val more = ItemStack(Items.EGG, 16)
        storage.insert(more)
        assertEquals(14, more.count)
    }

    @Test
    fun `random inserts and sorting conserve every item`() {
        val random = Random(1)
        val items = listOf(Items.DIRT, Items.EGG, Items.SHEARS)
        val expected = mutableMapOf(Items.DIRT to 0, Items.EGG to 0, Items.SHEARS to 0)
        repeat(500) {
            val item = items.random(random)
            val stack = ItemStack(item, random.nextInt(item.defaultMaxStackSize) + 1)
            val count = stack.count
            storage.insert(stack)
            expected.merge(item, count - stack.count, Int::plus)
            if (random.nextInt(3) == 0) {
                val removed = storage.removeItem(random.nextInt(18), random.nextInt(1, 20))
                if (!removed.isEmpty) expected.merge(removed.item, -removed.count, Int::plus)
            }
            if (random.nextInt(10) == 0) storage.sort()
            expected.forEach { (kind, amount) -> assertEquals(amount, saved.filter { it.`is`(kind) }.sumOf { it.count }) }
        }
    }

    @Test
    fun `items beyond the last slot are kept`() {
        satchel.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List(20) { ItemStack(Items.DIRT, it + 1) }))
        storage.setItem(0, ItemStack.EMPTY)
        storage.sort()
        assertEquals((2..20).sum(), saved.sumOf { it.count })
    }

    @Test
    fun `a used up stack takes nothing`() {
        satchel.shrink(1)
        val stack = ItemStack(Items.DIRT, 10)
        storage.insert(stack)
        assertEquals(10, stack.count)
        assertFalse(SatchelStorage.canStore(ItemStack(Items.SHULKER_BOX)))
    }

    @Test
    fun `filter has no duplicates and no gaps`() {
        val filter = AutoPickup(true, emptyList()).withFilter(5, Items.DIRT).withFilter(8, Items.EGG).withFilter(0, Items.EGG)
        assertEquals(listOf(Items.EGG), filter.filter.filter { it == Items.EGG })
        assertTrue(filter.accepts(ItemStack(Items.EGG)))
        assertFalse(filter.accepts(ItemStack(Items.APPLE)))
        assertTrue(filter.copy(filter = emptyList()).accepts(ItemStack(Items.APPLE)))
        assertFalse(filter.copy(enabled = false).accepts(ItemStack(Items.EGG)))
    }

    companion object {
        init {
            SharedConstants.tryDetectVersion()
            Bootstrap.bootStrap()
            // items only get their components once a world loads
            BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup()).forEach { it.apply() }
        }
    }
}
