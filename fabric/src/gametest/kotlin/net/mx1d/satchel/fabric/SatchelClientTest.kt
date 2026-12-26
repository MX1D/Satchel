package net.mx1d.satchel.fabric

import com.mojang.authlib.GameProfile
import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen
import net.minecraft.client.gui.screens.inventory.InventoryScreen
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.MinecraftServer
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.DyedItemColor
import net.minecraft.world.level.GameType
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.client.SatchelKey
import net.mx1d.satchel.client.SatchelScreen
import net.mx1d.satchel.gametest.join
import net.mx1d.satchel.gametest.satchel
import net.mx1d.satchel.gametest.storage
import net.mx1d.satchel.gametest.wear
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.items.ModComponents
import net.mx1d.satchel.items.Tier
import net.mx1d.satchel.worn.WornSatchel
import java.util.Properties
import java.util.UUID
import kotlin.random.Random

// a real client on a real server, the screenshots are for looking at
@Suppress("UnstableApiUsage")
object SatchelClientTest : FabricClientGameTest {
    private val colors = listOf(null, DyeColor.BLUE, DyeColor.GREEN, DyeColor.WHITE, DyeColor.RED)
    private val MinecraftServer.player get() = playerList.players.first { player -> Tier.entries.none { it.name == player.gameProfile.name() } }

    override fun runTest(context: ClientGameTestContext) {
        context.input.resizeWindow(1920, 1080)
        context.runOnClient<RuntimeException> {
            it.options.guiScale().set(3)
            it.resizeGui()
        }

        val local = Properties().apply { setProperty("server-ip", "127.0.0.1") }
        context.worldBuilder().createServer(local).use { server ->
            server.connect().use { connection ->
                connection.waitForChunksRender()
                server.runCommand("time set noon")
                server.run { it.player.setGameMode(GameType.SURVIVAL) }
                lineUp(context, server)
                openWithKey(context, server)
                screens(context, server)
                poses(context, server)
            }
            server.run { check(it.playerList.players.none { player -> player.containerMenu is SatchelMenu }) { "leaving should close the menu" } }
            server.connect().use { connection ->
                connection.waitForChunksRender()
                server.run { check(!WornSatchel.get(it.player).isEmpty) { "the satchel should still be worn after joining again" } }
                context.waitFor { client -> client.player?.let(Satchel.platform::getLook) != null }
            }
        }
    }

    private fun TestServerContext.run(action: (MinecraftServer) -> Unit) = runOnServer<RuntimeException>(action)

    private fun close(context: ClientGameTestContext) {
        context.input.pressKey(InputConstants.KEY_ESCAPE)
        context.waitFor { it.gui.screen() == null }
        context.waitTicks(2)
    }

    private fun screenshot(context: ClientGameTestContext, name: String) {
        context.runOnClient<RuntimeException> { it.gui.toastManager().clear() }
        context.waitTick()
        context.takeScreenshot(name)
    }

    private fun packed(tier: Tier, color: DyeColor?): ItemStack {
        val random = Random(tier.ordinal + 3)
        val items = BuiltInRegistries.ITEM.filter { it != Items.AIR }
        val stacks = List(tier.slots) { items.random(random).let { item -> if (random.nextInt(4) == 0) ItemStack.EMPTY else ItemStack(item, random.nextInt(item.defaultMaxStackSize) + 1) } }
        return satchel(tier, *stacks.toTypedArray()).apply { if (color != null) set(DataComponents.DYED_COLOR, DyedItemColor(color.textureDiffuseColor)) }
    }

    // other players with one satchel each, seen from behind and from the side
    private fun lineUp(context: ClientGameTestContext, server: TestServerContext) {
        server.run {
            val spot = it.player.position()
            for (tier in Tier.entries) {
                val other = it.player.level().join(GameProfile(UUID(0, tier.ordinal.toLong()), tier.name), spot.add(tier.ordinal * 1.4 - 2.8, 0.0, 3.0))
                other.yHeadRot = 0f
                other.wear(packed(tier, colors[tier.ordinal]))
            }
        }
        context.waitFor { client -> client.level?.players().orEmpty().count { Satchel.platform.getLook(it) != null } == Tier.entries.size }
        context.waitTicks(10)
        context.runOnClient<RuntimeException> { it.gui.hud.toggle() }
        context.input.lookAt(0f, 8f)
        screenshot(context, "tiers_from_behind")

        server.run { all -> all.playerList.players.filter { it != all.player }.forEach { other -> other.snapTo(other.position(), 150f, 0f); other.yHeadRot = 150f; other.yBodyRot = 150f } }
        context.waitTicks(30)
        screenshot(context, "tiers_from_the_front")
        server.run { all -> all.playerList.players.filter { it != all.player }.forEach { all.playerList.remove(it) } }
        context.runOnClient<RuntimeException> { it.gui.hud.toggle() }
    }

    private fun openWithKey(context: ClientGameTestContext, server: TestServerContext) {
        server.run { it.player.wear(satchel(Tier.LEATHER, ItemStack(Items.EGG, 10), ItemStack(Items.DIRT, 5), ItemStack(Items.EGG, 3))) }
        context.waitFor { client -> client.player?.let(Satchel.platform::getLook) != null }
        context.input.pressKey(SatchelKey.OPEN)
        context.waitForScreen(SatchelScreen::class.java)
        context.waitTicks(2)

        // sort and auto-pickup, both decided by the server
        clickButton(context) { it.minBy { button -> button.y } }
        clickButton(context) { it.filter { button -> button.visible }.minBy { button -> button.x } }
        server.run {
            val worn = WornSatchel.get(it.player)
            check(worn.storage.countItem(Items.EGG) == 13 && worn.storage.getItem(2).isEmpty) { "the satchel should be sorted, but has ${worn.storage.map { stack -> stack.toString() }.take(4)}" }
            check(worn.get(ModComponents.AUTO_PICKUP)?.enabled == true) { "auto-pickup should be on" }
        }
        context.input.pressKey(SatchelKey.OPEN)
        context.waitFor { it.gui.screen() == null }
    }

    private fun clickButton(context: ClientGameTestContext, choose: (List<ImageButton>) -> ImageButton) =
        click(context) { client -> choose(client.gui.screen()!!.children().filterIsInstance<ImageButton>()).let { it.x + 6 to it.y + 6 } }

    private fun click(context: ClientGameTestContext, position: (Minecraft) -> Pair<Int, Int>) {
        val (x, y) = context.computeOnClient<Pair<Double, Double>, RuntimeException> { client ->
            val scale = client.window.guiScale.toDouble()
            position(client).let { (x, y) -> x * scale to y * scale }
        }
        context.input.setCursorPos(x, y)
        context.waitTick()
        context.input.pressMouse(InputConstants.MOUSE_BUTTON_LEFT)
        context.waitTicks(5)
    }

    private fun screens(context: ClientGameTestContext, server: TestServerContext) {
        for (tier in Tier.entries) {
            server.run { all ->
                all.player.wear(packed(tier, colors[tier.ordinal]))
                repeat(20) { slot -> all.player.inventory.setItem(slot, ItemStack(listOf(Items.COBBLESTONE, Items.TORCH, Items.BREAD)[slot % 3], slot + 1)) }
            }
            context.waitTicks(3)
            context.input.setCursorPos(5.0, 5.0)
            context.input.pressKey(SatchelKey.OPEN)
            context.waitForScreen(SatchelScreen::class.java)
            context.waitTicks(3)
            screenshot(context, "screen_${tier.id}")
            if (tier == Tier.NETHERITE) search(context)
            close(context)
        }

        context.input.pressKey { it.keyInventory }
        context.waitForScreen(InventoryScreen::class.java)
        context.waitTicks(3)
        screenshot(context, "survival_inventory")
        close(context)

        server.run { it.player.setGameMode(GameType.CREATIVE) }
        context.waitTicks(3)
        context.input.pressKey { it.keyInventory }
        context.waitTicks(5)
        context.waitForScreen(CreativeModeInventoryScreen::class.java)
        // the inventory tab sticks out at the bottom right
        click(context) { client -> client.gui.screen()!!.let { (it.width + 195) / 2 - 14 to (it.height + 136) / 2 + 14 } }
        screenshot(context, "creative_inventory")
        close(context)
        server.run { it.player.setGameMode(GameType.SURVIVAL) }
    }

    // typing e or b must not close the screen
    private fun search(context: ClientGameTestContext) {
        click(context) { client -> client.gui.screen()!!.children().filterIsInstance<EditBox>().first().let { it.x + 6 to it.y + 6 } }
        context.input.pressKey(InputConstants.KEY_E)
        context.input.typeChars("e")
        context.input.pressKey(InputConstants.KEY_B)
        context.input.typeChars("b")
        context.waitTicks(2)
        check(context.computeOnClient<String?, RuntimeException> { client -> client.gui.screen()?.children()?.filterIsInstance<EditBox>()?.first()?.value } == "eb") { "the search field should have both letters" }
        screenshot(context, "search")
    }

    private fun poses(context: ClientGameTestContext, server: TestServerContext) {
        context.runOnClient<RuntimeException> {
            it.gui.hud.toggle()
            it.options.setCameraType(CameraType.THIRD_PERSON_BACK)
        }
        context.input.lookAt(20f, 10f)
        val chests = mapOf("plain" to ItemStack.EMPTY, "armor" to ItemStack(Items.IRON_CHESTPLATE), "elytra" to ItemStack(Items.ELYTRA))
        for ((name, chest) in chests) {
            server.run { it.player.setItemSlot(EquipmentSlot.CHEST, chest.copy()) }
            context.waitTicks(10)
            screenshot(context, "worn_$name")
            context.input.holdKey { it.keyShift }
            context.waitTicks(10)
            screenshot(context, "sneaking_$name")
            context.input.releaseKey { it.keyShift }
            context.input.holdKey { it.keyUp }
            context.waitTicks(8)
            screenshot(context, "walking_$name")
            context.input.releaseKey { it.keyUp }
        }
        context.runOnClient<RuntimeException> {
            it.gui.hud.toggle()
            it.options.setCameraType(CameraType.FIRST_PERSON)
        }
    }
}
