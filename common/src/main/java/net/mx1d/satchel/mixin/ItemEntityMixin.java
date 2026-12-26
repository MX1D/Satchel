package net.mx1d.satchel.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.mx1d.satchel.storage.AutoPickup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemEntity.class)
public class ItemEntityMixin {
    // satchels that collect this item come before the inventory
    @WrapOperation(
        method = "playerTouch",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;add(Lnet/minecraft/world/item/ItemStack;)Z")
    )
    private boolean collectIntoSatchel(Inventory inventory, ItemStack stack, Operation<Boolean> original) {
        boolean collected = AutoPickup.collect(inventory.player, stack);
        return stack.isEmpty() || original.call(inventory, stack) || collected;
    }
}
