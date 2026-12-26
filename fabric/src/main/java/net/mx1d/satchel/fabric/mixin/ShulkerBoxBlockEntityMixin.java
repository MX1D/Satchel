package net.mx1d.satchel.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ShulkerBoxBlockEntity.class)
public class ShulkerBoxBlockEntityMixin {
    // vanilla's hoppers only know that shulker boxes don't go in here, NeoForge already asks the item
    @ModifyReturnValue(method = "canPlaceItemThroughFace", at = @At("RETURN"))
    private boolean askTheItem(boolean canPlace, @Local(argsOnly = true) ItemStack stack) {
        return canPlace && stack.getItem().canFitInsideContainerItems();
    }
}
