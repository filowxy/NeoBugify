/*
 * Copyright (C) 2023, Ampflower
 *
 * This software is subject to the terms of the Zlib License.
 * If a copy was not distributed with this file, you can obtain one at
 * https://github.com/Modflower/8187/blob/trunk/LICENSE
 *
 * Source: https://github.com/Modflower/8187
 * SPDX-License-Identifier: Zlib
 */

package dev.isxander.debugify.mixins.gameplay.mc8187;

import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

// Fixes MC-8187, offsets for 2x2 saplings at starting height
// Original mod: flwr-8187 by Ampflower
// https://modrinth.com/mod/8187
// https://github.com/Modflower/8187
@BugFix(id = "MC-8187", category = FixCategory.GAMEPLAY, env = BugFix.Env.SERVER, modConflicts = "flwr-8187")
@Mixin(TreeFeature.class)
public class MixinTreeFeature {
	// Turn -1 into 0 when the trunk minimum size is 1
	// Known ceiling: poorly implemented 3x3 trees may be checked as 2x2
	@SuppressWarnings("MethodMayBeStatic") // Not applicable
	@ModifyVariable(method = "getMaxFreeTreeHeight",
			at = @At(value = "STORE", ordinal = 0),
			slice = @Slice(from = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/levelgen/feature/featuresize/FeatureSize;getSizeAtHeight(II)I")),
			allow = 1, ordinal = 3)
	private int fixOffset(int startValue, LevelSimulatedReader world, int i, BlockPos pos, TreeConfiguration config) {
		return fixOffsetImpl(startValue, i, config);
	}

	// Apply the same correction to the second captured variable
	@SuppressWarnings("MethodMayBeStatic") // Not applicable
	@ModifyVariable(method = "getMaxFreeTreeHeight",
			at = @At(value = "STORE", ordinal = 0),
			slice = @Slice(from = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/levelgen/feature/featuresize/FeatureSize;getSizeAtHeight(II)I")),
			allow = 1, ordinal = 4)
	private int fixOffset2(int startValue, LevelSimulatedReader world, int i, BlockPos pos, TreeConfiguration config) {
		return fixOffsetImpl(startValue, i, config);
	}


	private static int fixOffsetImpl(int startValue, int i, TreeConfiguration config) {
		//  Roughly height == 0 && trunk == 1
		if (startValue == -1 && config.minimumSize.getSizeAtHeight(i, 0) == 1) {
			return 0;
		}
		return startValue;
	}
}
