package net.mx1d.satchel.client

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.components.ImageButton
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.WidgetSprites
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.component.DyedItemColor
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.gui.SatchelMenu
import net.mx1d.satchel.gui.SatchelMenu.PickupState
import net.mx1d.satchel.worn.WornSatchel

private const val WIDTH = 176
private const val HEADER = 17
private const val LABEL_HEIGHT = 14
private const val PLAYER_HEIGHT = 76

private const val PANEL_X = -70
private const val PANEL_Y = 8
private const val PANEL_WIDTH = 68
private const val PANEL_HEIGHT = 90

private const val SEARCH_WIDTH = 55
private const val BUTTON = 12

private const val LABEL_COLOR = 0xFF4A3B30.toInt()
private const val SHADE = 0xB0D9C7A3.toInt()

private val LEATHER = Satchel.id("leather")
private val STITCHES = Satchel.id("stitches")
private val CANVAS = Satchel.id("canvas")
private val SLOT = Satchel.id("slot")
private val FILTER_SLOT = Satchel.id("filter_slot")
private val LOCKED_SLOT = Satchel.id("locked_slot")
private val SEARCH = Satchel.id("search")

class SatchelScreen(menu: SatchelMenu, inventory: Inventory, title: Component) :
    AbstractContainerScreen<SatchelMenu>(menu, inventory, title, WIDTH, HEADER + 3 + menu.tier.rows * 18 + LABEL_HEIGHT + PLAYER_HEIGHT + 7) {

    private lateinit var searchBox: EditBox
    private lateinit var pickupOn: ImageButton
    private lateinit var pickupOff: ImageButton
    private val query get() = searchBox.value.trim()

    private val color: Int
        get() {
            val player = minecraft.player ?: return DyedItemColor.LEATHER_COLOR
            val satchel = if (menu.place == SatchelMenu.WORN) WornSatchel.get(player) else player.inventory.getItem(menu.place)
            return ARGB.opaque(DyedItemColor.getOrDefault(satchel, DyedItemColor.LEATHER_COLOR))
        }

    override fun init() {
        super.init()

        val oldSearch = if (::searchBox.isInitialized) searchBox.value else ""
        searchBox = EditBox(font, leftPos + WIDTH - 21 - SEARCH_WIDTH + 11, topPos + 5, SEARCH_WIDTH - 13, 9, gui("search")).apply {
            setMaxLength(50)
            isBordered = false
            setTextShadow(false)
            setTextColor(LABEL_COLOR)
            value = oldSearch
        }
        addRenderableWidget(searchBox)

        button("sort", WIDTH - 7 - BUTTON, 3, SatchelMenu.SORT_BUTTON)
        button("deposit", WIDTH - 7 - BUTTON, HEADER + 3 + menu.tier.rows * 18, SatchelMenu.DEPOSIT_BUTTON)
        pickupOn = button("pickup_on", PANEL_X + PANEL_WIDTH - 7 - BUTTON, PANEL_Y + 7, SatchelMenu.PICKUP_BUTTON)
        pickupOff = button("pickup_off", PANEL_X + PANEL_WIDTH - 7 - BUTTON, PANEL_Y + 7, SatchelMenu.PICKUP_BUTTON)
        showPickupState()
    }

    private fun gui(key: String): Component = Component.translatable("gui.satchel.$key")

    private fun button(name: String, x: Int, y: Int, id: Int): ImageButton {
        val sprites = WidgetSprites(Satchel.id(name), Satchel.id("${name}_highlighted"))
        val button = ImageButton(leftPos + x, topPos + y, BUTTON, BUTTON, sprites, {
            minecraft.gameMode?.handleInventoryButtonClick(menu.containerId, id)
        }, gui(name))
        button.setTooltip(Tooltip.create(gui(name)))
        return addRenderableWidget(button)
    }

    private fun showPickupState() {
        pickupOn.visible = menu.pickup == PickupState.ON
        pickupOff.visible = menu.pickup == PickupState.OFF
    }

    override fun containerTick() {
        super.containerTick()
        showPickupState()
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        super.extractBackground(graphics, mouseX, mouseY, delta)

        window(graphics, 0, 0, imageWidth, imageHeight, HEADER)
        window(graphics, PANEL_X, PANEL_Y, PANEL_WIDTH, PANEL_HEIGHT, 5)

        graphics.sprite(CANVAS, WIDTH - 21 - SEARCH_WIDTH, 3, SEARCH_WIDTH, BUTTON)
        graphics.sprite(SEARCH, WIDTH - 21 - SEARCH_WIDTH + 1, 4, 10, 10)

        for (slot in menu.slots) {
            val sprite = when {
                slot in menu.filterSlots -> FILTER_SLOT
                slot.container === minecraft.player?.inventory && slot.containerSlot == menu.place -> LOCKED_SLOT
                else -> SLOT
            }
            graphics.sprite(sprite, slot.x - 1, slot.y - 1, 18, 18)
        }
    }

    // canvas inside a frame made of the satchel's own leather
    private fun window(graphics: GuiGraphicsExtractor, x: Int, y: Int, width: Int, height: Int, header: Int) {
        graphics.sprite(LEATHER, x, y, width, height, color)
        graphics.sprite(STITCHES, x, y, width, height)
        graphics.sprite(CANVAS, x + 5, y + header, width - 10, height - header - 5)
    }

    private fun GuiGraphicsExtractor.sprite(sprite: Identifier, x: Int, y: Int, width: Int, height: Int, color: Int = -1) =
        blitSprite(RenderPipelines.GUI_TEXTURED, sprite, leftPos + x, topPos + y, width, height, color)

    override fun extractLabels(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        // light leather needs dark text
        val bright = ARGB.red(color) * 0.3 + ARGB.green(color) * 0.59 + ARGB.blue(color) * 0.11 > 150
        val space = WIDTH - 21 - SEARCH_WIDTH - 12
        val name = if (font.width(title) <= space) title.string else font.plainSubstrByWidth(title.string, space - font.width("...")).trimEnd() + "..."
        graphics.text(font, name, 8, 5, if (bright) LABEL_COLOR else 0xFFFFF4DC.toInt(), !bright)

        // the hint of a text field always has a shadow, which is hard to read on canvas
        if (searchBox.value.isEmpty() && !searchBox.isFocused) graphics.text(font, gui("search"), searchBox.x - leftPos, 5, LABEL_COLOR, false)

        graphics.text(font, playerInventoryTitle, 8, HEADER + 6 + menu.tier.rows * 18, LABEL_COLOR, false)
        graphics.text(font, gui("pickup"), PANEL_X + 8, PANEL_Y + 9, LABEL_COLOR, false)
    }

    override fun extractSlots(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        super.extractSlots(graphics, mouseX, mouseY)
        if (menu.pickup == PickupState.DISABLED) shade(graphics, menu.filterSlots)
        if (query.isNotEmpty()) shade(graphics, menu.storageSlots.filter { !it.item.hoverName.string.contains(query, ignoreCase = true) || !it.hasItem() })
    }

    private fun shade(graphics: GuiGraphicsExtractor, slots: List<Slot>) =
        slots.forEach { graphics.fill(it.x, it.y, it.x + 16, it.y + 16, SHADE) }

    override fun extractTooltip(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int) {
        super.extractTooltip(graphics, mouseX, mouseY)
        if (hoveredSlot in menu.filterSlots && hoveredSlot?.hasItem() == false && menu.carried.isEmpty) {
            graphics.setTooltipForNextFrame(gui(if (menu.pickup == PickupState.DISABLED) "pickup_disabled" else "filter"), mouseX, mouseY)
        }
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (!searchBox.isMouseOver(event.x(), event.y())) focused = null
        return super.mouseClicked(event, doubleClick)
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        // typing an e or a number must not close the screen or swap items
        if (searchBox.isFocused && !event.isEscape) {
            searchBox.keyPressed(event)
            return true
        }
        if (SatchelKey.OPEN.matches(event)) {
            onClose()
            return true
        }
        return super.keyPressed(event)
    }

    override fun hasClickedOutside(mouseX: Double, mouseY: Double, left: Int, top: Int): Boolean {
        val overPanel = mouseX >= left + PANEL_X && mouseX < left && mouseY >= top + PANEL_Y && mouseY < top + PANEL_Y + PANEL_HEIGHT
        return !overPanel && super.hasClickedOutside(mouseX, mouseY, left, top)
    }
}
