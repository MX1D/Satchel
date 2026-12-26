package net.mx1d.satchel.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.mx1d.satchel.worn.BackContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @Unique
    private static final Identifier satchel$FRAME = Identifier.withDefaultNamespace("container/slot");

    // the frames of the other slots are painted on vanilla's background, creative wraps the slot but keeps its container
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void drawBackSlotFrame(GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        if (slot.container instanceof BackContainer) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, satchel$FRAME, slot.x - 1, slot.y - 1, 18, 18);
        }
    }
}
