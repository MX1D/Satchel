package net.mx1d.satchel.mixin.client;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.mx1d.satchel.Satchel;
import net.mx1d.satchel.client.render.SatchelLayer;
import net.mx1d.satchel.client.render.SatchelWearer;
import net.mx1d.satchel.worn.SatchelLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<T extends Avatar> extends LivingEntityRenderer<T, AvatarRenderState, PlayerModel> {
    private AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void addSatchelLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        addLayer(new SatchelLayer(this));
    }

    @Inject(
        method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
        at = @At("TAIL")
    )
    private void extractSatchel(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        SatchelLook look = avatar instanceof Player player ? Satchel.INSTANCE.getPlatform().getLook(player) : null;
        ((SatchelWearer) state).setSatchelLook(look);
        // there is no room for both, but an elytra still needs to know about the cape for its texture
        if (look != null && !state.chestEquipment.has(DataComponents.GLIDER)) state.showCape = false;
    }
}
