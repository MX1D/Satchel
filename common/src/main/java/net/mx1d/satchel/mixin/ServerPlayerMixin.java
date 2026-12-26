package net.mx1d.satchel.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.mx1d.satchel.gui.SatchelMenu;
import net.mx1d.satchel.worn.WornSatchel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void updateSatchelLook(CallbackInfo ci) {
        WornSatchel.updateLook((ServerPlayer) (Object) this);
    }

    // the item on the cursor has to be back in the satchel or the inventory before those drop
    @Inject(method = "die", at = @At("HEAD"))
    private void closeSatchel(DamageSource source, CallbackInfo ci) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (player.containerMenu instanceof SatchelMenu) player.closeContainer();
    }
}
