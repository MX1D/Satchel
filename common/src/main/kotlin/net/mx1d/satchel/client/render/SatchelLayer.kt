package net.mx1d.satchel.client.render

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.model.player.PlayerModel
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.RenderLayerParent
import net.minecraft.client.renderer.entity.layers.RenderLayer
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.util.ARGB
import net.mx1d.satchel.Satchel
import net.mx1d.satchel.items.Tier

class SatchelLayer(parent: RenderLayerParent<AvatarRenderState, PlayerModel>) : RenderLayer<AvatarRenderState, PlayerModel>(parent) {
    private val model = SatchelModel(SatchelModel.createLayer().bakeRoot())

    override fun submit(poseStack: PoseStack, collector: SubmitNodeCollector, light: Int, state: AvatarRenderState, yRot: Float, xRot: Float) {
        val look = (state as SatchelWearer).satchelLook ?: return

        poseStack.pushPose()
        parentModel.body.translateAndRotate(poseStack)
        // the leather takes the dye, the straps and fittings on top keep their own colours
        coloredCutoutModelCopyLayerRender(model, LEATHER, poseStack, collector, light, state, ARGB.opaque(look.color), 0)
        coloredCutoutModelCopyLayerRender(model, FITTINGS.getValue(look.tier), poseStack, collector, light, state, -1, 1)
        poseStack.popPose()
    }

    companion object {
        private val LEATHER = Satchel.id("textures/entity/satchel/leather.png")
        private val FITTINGS = Tier.entries.associateWith { Satchel.id("textures/entity/satchel/${it.id}.png") }
    }
}
