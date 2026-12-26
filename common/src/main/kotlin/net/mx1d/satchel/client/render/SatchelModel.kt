package net.mx1d.satchel.client.render

import net.minecraft.client.model.Model
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.CubeDeformation
import net.minecraft.client.model.geom.builders.CubeListBuilder
import net.minecraft.client.model.geom.builders.LayerDefinition
import net.minecraft.client.model.geom.builders.MeshDefinition
import net.minecraft.client.renderer.entity.state.AvatarRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.core.component.DataComponents
import net.minecraft.util.Mth
import net.mx1d.satchel.items.Tier

// drawn in the space of the player's body, so it leans and sneaks along
class SatchelModel(root: ModelPart) : Model<AvatarRenderState>(root, RenderTypes::entityCutout) {
    private val bag = root.getChild("bag")
    private val pouches = bag.getChild("pouches")
    private val bedroll = bag.getChild("bedroll")
    private val straps = root.getChild("straps")
    private val wideStraps = root.getChild("wide_straps")

    override fun setupAnim(state: AvatarRenderState) {
        super.setupAnim(state)
        val tier = (state as SatchelWearer).satchelLook?.tier ?: return
        pouches.visible = tier >= Tier.IRON
        bedroll.visible = tier >= Tier.DIAMOND

        val elytra = state.chestEquipment.has(DataComponents.GLIDER)
        val armor = !elytra && !state.chestEquipment.isEmpty
        straps.visible = !armor
        wideStraps.visible = armor

        // bounces a little with every step
        bag.xRot = Mth.abs(Mth.sin(state.walkAnimationPos * 0.6662)) * minOf(state.walkAnimationSpeed, 1f) * BOUNCE
        when {
            armor -> bag.z += ARMOR_DEPTH
            // on top of the folded wings, which hang at an angle
            elytra -> {
                bag.z += ELYTRA_DEPTH
                bag.xRot += minOf(state.elytraRotX, 0.45f)
            }
        }
    }

    companion object {
        private const val BACK = 2f
        private const val ARMOR_DEPTH = 1f
        private const val ELYTRA_DEPTH = 3.2f
        private const val BOUNCE = 0.07f

        fun createLayer(): LayerDefinition {
            val mesh = MeshDefinition()
            val bag = mesh.root.addOrReplaceChild(
                "bag",
                CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-4f, 1f, 0f, 8f, 9f, 4f)
                    .texOffs(0, 13).addBox(-4f, 1f, 0f, 8f, 5f, 4f, CubeDeformation(0.3f))
                    .texOffs(24, 0).addBox(-3f, 6.5f, 4f, 6f, 3f, 1f)
                    .texOffs(38, 0).addBox(-1f, 4.5f, 3.6f, 2f, 3f, 1f),
                PartPose.offset(0f, 0f, BACK)
            )
            bag.addOrReplaceChild(
                "pouches",
                CubeListBuilder.create()
                    .texOffs(24, 4).addBox(4f, 4f, 0.5f, 2f, 5f, 3f)
                    .texOffs(24, 4).mirror().addBox(-6f, 4f, 0.5f, 2f, 5f, 3f),
                PartPose.ZERO
            )
            bag.addOrReplaceChild("bedroll", CubeListBuilder.create().texOffs(0, 22).addBox(-5f, 10f, 0.5f, 10f, 3f, 3f), PartPose.ZERO)

            mesh.root.addOrReplaceChild("straps", straps(0.35f), PartPose.ZERO)
            mesh.root.addOrReplaceChild("wide_straps", straps(1.1f), PartPose.ZERO)
            return LayerDefinition.create(mesh, 64, 32)
        }

        private fun straps(size: Float) = CubeListBuilder.create()
            .texOffs(40, 8).addBox(1.5f, 0f, -2f, 2f, 9f, 4f, CubeDeformation(size))
            .texOffs(40, 8).mirror().addBox(-3.5f, 0f, -2f, 2f, 9f, 4f, CubeDeformation(size))
    }
}
