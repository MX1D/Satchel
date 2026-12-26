package net.mx1d.satchel.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.inventory.InventoryMenu;
import net.mx1d.satchel.worn.BackSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
    @Shadow
    public ServerPlayer player;

    // vanilla only lets creative players change the slots it knows, the last one is the offhand
    @ModifyExpressionValue(method = "handleSetCreativeModeSlot", at = @At(value = "CONSTANT", args = "intValue=" + InventoryMenu.SHIELD_SLOT))
    private int allowBackSlot(int lastSlot, @Local(argsOnly = true) ServerboundSetCreativeModeSlotPacket packet) {
        int slot = packet.slotNum();
        InventoryMenu menu = player.inventoryMenu;
        return slot > lastSlot && slot < menu.slots.size() && menu.getSlot(slot) instanceof BackSlot ? slot : lastSlot;
    }
}
