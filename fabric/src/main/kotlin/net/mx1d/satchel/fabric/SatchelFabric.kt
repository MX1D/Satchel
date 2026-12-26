package net.mx1d.satchel.fabric

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.loot.v3.LootTableEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.entries.NestedLootTable
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gui.ModMenus
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.ModItems
import net.mx1d.satchel.packets.OpenSatchel
import net.mx1d.satchel.worn.WornSatchel

object SatchelFabric : ModInitializer {
    private val LOST_SATCHEL = ResourceKey.create(Registries.LOOT_TABLE, Satchel.id("chests/lost_satchel"))
    private val LOOT_CHESTS = listOf("abandoned_camp_common_chest", "abandoned_mineshaft", "shipwreck_supply", "simple_dungeon", "village/village_tannery")
        .map { Identifier.withDefaultNamespace("chests/$it") }

    override fun onInitialize() {
        Satchel.start(FabricPlatform)
        ModComponents.register()
        ModItems.register()
        ModMenus.register()

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register { output ->
            ModItems.SATCHELS.values.forEach { output.accept(it) }
        }

        PayloadTypeRegistry.serverboundPlay().register(OpenSatchel.TYPE, OpenSatchel.STREAM_CODEC)
        ServerPlayNetworking.registerGlobalReceiver(OpenSatchel.TYPE) { _, context -> WornSatchel.open(context.player()) }

        LootTableEvents.MODIFY.register { table, builder, _, registries ->
            if (table.identifier() in LOOT_CHESTS) {
                builder.withPool(LootPool.lootPool().add(NestedLootTable.lootTableReference(registries.getOrThrow(LOST_SATCHEL))))
            }
        }
    }
}
