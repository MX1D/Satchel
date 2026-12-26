package net.mx1d.satchel.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.mx1d.satchel.worn.BackSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin extends AbstractContainerMenu {
    @Unique
    private Slot satchel$backSlot;

    private InventoryMenuMixin(MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void addBackSlot(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        satchel$backSlot = addSlot(new BackSlot(owner));
    }

    // Vanilla already moves it out of the back slot, this is only the way in. The result of a recipe has to stay with vanilla
    // as well: taking it out here would leave the ingredients in the grid.
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void wearSatchel(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = slots.get(slotIndex);
        if (slotIndex == InventoryMenu.RESULT_SLOT || slot == satchel$backSlot) return;
        if (satchel$backSlot.hasItem() || !satchel$backSlot.mayPlace(slot.getItem())) return;

        ItemStack satchel = slot.getItem();
        slot.setByPlayer(ItemStack.EMPTY, satchel);
        satchel$backSlot.setByPlayer(satchel, ItemStack.EMPTY);
        cir.setReturnValue(ItemStack.EMPTY);
    }
}
