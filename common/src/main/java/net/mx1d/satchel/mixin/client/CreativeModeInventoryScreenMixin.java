package net.mx1d.satchel.mixin.client;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import net.mx1d.satchel.worn.BackSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CreativeModeInventoryScreen.class)
public class CreativeModeInventoryScreenMixin {
    @Unique
    private static final String SLOT_WRAPPER =
        "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V";

    // the creative screen places every slot itself and would put this one on top of the hotbar
    @ModifyArg(method = "selectTab", at = @At(value = "INVOKE", target = SLOT_WRAPPER), index = 2)
    private int placeBackSlotX(Slot target, int index, int x, int y) {
        return target instanceof BackSlot ? 127 : x;
    }

    @ModifyArg(method = "selectTab", at = @At(value = "INVOKE", target = SLOT_WRAPPER), index = 3)
    private int placeBackSlotY(Slot target, int index, int x, int y) {
        return target instanceof BackSlot ? 20 : y;
    }
}
