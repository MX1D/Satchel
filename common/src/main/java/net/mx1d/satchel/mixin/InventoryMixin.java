package net.mx1d.satchel.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.mx1d.satchel.worn.WornSatchel;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Predicate;

@Mixin(Inventory.class)
public class InventoryMixin {
    @Shadow
    @Final
    public Player player;

    // for the clear command
    @ModifyReturnValue(method = "clearOrCountMatchingItems", at = @At("RETURN"))
    private int clearWornSatchel(int count, Predicate<ItemStack> predicate, boolean countingOnly, int amountToRemove, Container craftSlots) {
        return count + WornSatchel.clearOrCount(player, predicate, amountToRemove - count, countingOnly);
    }
}
