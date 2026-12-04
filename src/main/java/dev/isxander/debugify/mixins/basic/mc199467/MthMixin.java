/*
 * SPDX-License-Identifier: LGPL-3.0-only
 */
package dev.isxander.debugify.mixins.basic.mc199467;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@BugFix(id = "MC-199467", category = FixCategory.BASIC, env = BugFix.Env.SERVER)
@Mixin(Mth.class)
public class MthMixin {
    @Shadow @Final public static float TWO_PI;

    // Reduce large cosine angles
    @ModifyVariable(method = "cos", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static float modifyCosRadians(float value) {
        return value % TWO_PI;
    }

    // Reduce large sine angles
    @ModifyVariable(method = "sin", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static float modifySinRadians(float value) {
        return value % TWO_PI;
    }
}
