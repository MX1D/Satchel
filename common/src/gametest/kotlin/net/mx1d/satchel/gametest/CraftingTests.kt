package net.mx1d.satchel.gametest

import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.gametest.framework.GameTestHelper
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.item.component.ItemContainerContents
import net.minecraft.world.item.crafting.CraftingInput
import net.minecraft.world.item.crafting.RecipeType
import net.minecraft.world.item.crafting.SmithingRecipeInput
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.phys.Vec3
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.ModItems
import net.mx1d.satchel.items.SatchelItem
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.storage.AutoPickup

object CraftingTests {

    fun upgradesKeepEverything(helper: GameTestHelper) {
        val original = satchel(Tier.LEATHER, ItemStack(Items.DIAMOND, 3), ItemStack(Items.APPLE, 64)).apply {
            set(DataComponents.CUSTOM_NAME, Component.literal("Field kit"))
            set(DataComponents.DYED_COLOR, DyedItemColor(0x3366CC))
            set(ModComponents.AUTO_PICKUP, AutoPickup(true, listOf(Items.APPLE)))
        }
        var satchel = original
        for ((material, tier) in listOf(Items.COPPER_INGOT to Tier.COPPER, Items.IRON_INGOT to Tier.IRON, Items.DIAMOND to Tier.DIAMOND)) {
            helper.assertTrue(helper.craft(satchel, *Array(3) { ItemStack(material) }).isEmpty, "three are not enough for $tier")
            satchel = helper.craft(satchel, *Array(4) { ItemStack(material) })
            helper.assertTrue(satchel.`is`(ModItems.SATCHELS.getValue(tier)), "expected a $tier satchel, got $satchel")
        }

        val input = SmithingRecipeInput(ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), satchel, ItemStack(Items.NETHERITE_INGOT))
        satchel = helper.level.server.recipeManager.getRecipeFor(RecipeType.SMITHING, input, helper.level).orElseThrow().value().assemble(input)
        helper.assertTrue(satchel.`is`(ModItems.SATCHELS.getValue(Tier.NETHERITE)), "expected a netherite satchel, got $satchel")
        helper.assertValueEqual(satchel.componentsPatch, original.componentsPatch, "contents, name, colour and filter")
        helper.succeed()
    }

    fun dyesLikeLeather(helper: GameTestHelper) {
        val dyed = helper.craft(satchel(Tier.IRON, ItemStack(Items.EGG, 5)), ItemStack(Items.DYE.pick(DyeColor.BLUE)), ItemStack(Items.DYE.pick(DyeColor.WHITE)))
        val boots = helper.craft(ItemStack(Items.LEATHER_BOOTS), ItemStack(Items.DYE.pick(DyeColor.BLUE)), ItemStack(Items.DYE.pick(DyeColor.WHITE)))
        helper.assertTrue(dyed.has(DataComponents.DYED_COLOR), "the satchel should be dyed")
        helper.assertTrue(dyed.get(DataComponents.DYED_COLOR) == boots.get(DataComponents.DYED_COLOR), "the colour should match dyed boots")
        helper.assertValueEqual(dyed.storage.getItem(0).count, 5, "eggs")
        helper.succeed()
    }

    fun shiftClickedRecipesUseTheSatchel(helper: GameTestHelper) {
        val player = helper.join()
        val menu = player.inventoryMenu
        menu.craftSlots.setItem(0, satchel(Tier.LEATHER, ItemStack(Items.DIAMOND, 5)))
        menu.craftSlots.setItem(1, ItemStack(Items.DYE.pick(DyeColor.BLUE)))
        helper.assertTrue(menu.getSlot(InventoryMenu.RESULT_SLOT).item.has(DataComponents.DYED_COLOR), "the result should be a dyed satchel")
        menu.click(player, InventoryMenu.RESULT_SLOT, ContainerInput.QUICK_MOVE)
        helper.assertTrue(menu.craftSlots.isEmpty, "the ingredients should be used up")
        helper.assertTrue(player.countItems()[Items.DIAMOND] == 5, "there should still be 5 diamonds")
        player.leave()
        helper.succeed()
    }

    // each loader adds the loot in its own way
    fun foundInChests(helper: GameTestHelper) {
        val params = LootParams.Builder(helper.level)
            .withParameter(LootContextParams.ORIGIN, helper.absoluteVec(Vec3.ZERO))
            .create(LootContextParamSets.CHEST)
        for (chest in listOf("abandoned_camp_common_chest", "abandoned_mineshaft", "shipwreck_supply", "simple_dungeon", "village/village_tannery")) {
            val table = helper.level.server.reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("chests/$chest")))
            val found = (1..300).flatMap { table.getRandomItems(params) }.filter { it.item is SatchelItem }
            helper.assertTrue(found.size in 15..90, "found ${found.size} satchels in 300 $chest chests")
            helper.assertTrue(found.all { it.has(DataComponents.DYED_COLOR) }, "lost satchels should be dyed")
            helper.assertTrue(found.all { it.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).size() == 3 }, "lost satchels should have something inside")
        }
        helper.succeed()
    }

    private fun GameTestHelper.craft(vararg items: ItemStack): ItemStack {
        val input = CraftingInput.of(3, 3, items.toList() + List(9 - items.size) { ItemStack.EMPTY })
        return level.server.recipeManager.getRecipeFor(RecipeType.CRAFTING, input, level).map { it.value().assemble(input) }.orElse(ItemStack.EMPTY)
    }
}
