// SPDX-License-Identifier: LGPL-3.0-only
package dev.isxander.debugify.client.mixins.basic.mc197260;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;

@BugFix(id = "MC-197260", category = FixCategory.BASIC, env = BugFix.Env.CLIENT)
@Mixin(ArmorStandRenderer.class)
public abstract class ArmorStandRendererMixin extends LivingEntityRendererMixin<ArmorStand, ArmorStandArmorModel> {
    @Unique
    private static final int[] debugify$LIGHT_OFFSETS = {-1, 2, 3};

    /**
     * Overrides the light level passed to the renderer, with the maximum of:
     * <ul>
     *     <li>The block below the armor stand</li>
     *     <li>Bottom of the armor stand</li>
     *     <li>Top of the armor stand</li>
     *     <li>The block above the armor stand</li>
     * </ul>
     */
    @Override
    public int modifyLightLevel(int providedLightLevel, ArmorStand livingEntity, float f, float g, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider) {
        if (providedLightLevel >= LightTexture.FULL_BRIGHT) return providedLightLevel;

        BlockPos base = livingEntity.blockPosition();
        LevelReader level = livingEntity.level();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int brightest = providedLightLevel;

        for (int offset : debugify$LIGHT_OFFSETS) {
            pos.set(base.getX(), base.getY() + offset, base.getZ());
            int block = level.getBrightness(LightLayer.BLOCK, pos);
            int sky = level.getBrightness(LightLayer.SKY, pos);
            brightest = Math.max(brightest, LightTexture.pack(block, sky));
        }

        return brightest;
    }
}
