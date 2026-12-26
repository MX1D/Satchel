package net.mx1d.satchel.mixin.client;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.mx1d.satchel.client.render.SatchelWearer;
import net.mx1d.satchel.worn.SatchelLook;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements SatchelWearer {
    @Unique
    private @Nullable SatchelLook satchel$look;

    @Override
    public @Nullable SatchelLook getSatchelLook() {
        return satchel$look;
    }

    @Override
    public void setSatchelLook(@Nullable SatchelLook look) {
        satchel$look = look;
    }
}
