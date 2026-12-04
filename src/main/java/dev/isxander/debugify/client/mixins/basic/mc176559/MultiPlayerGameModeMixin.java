// SPDX-License-Identifier: LGPL-3.0-only
package dev.isxander.debugify.client.mixins.basic.mc176559;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.debugify.fixes.BugFix;
import dev.isxander.debugify.fixes.FixCategory;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

@BugFix(id = "MC-176559", category = FixCategory.BASIC, env = BugFix.Env.CLIENT)
@Mixin(value = MultiPlayerGameMode.class, priority = 1010)
public class MultiPlayerGameModeMixin {
    // Fabric API also redirects here. WrapOperation is compatible
    @WrapOperation(method = "sameDestroyTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shouldCauseBlockBreakReset(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean shouldCauseBlockBreakReset(ItemStack destroyingItem, ItemStack mainHandItem, Operation<Boolean> original) {
        return !isSameItemSameComponentsIgnoringDurability(destroyingItem, mainHandItem);
    }

    @Unique
    private boolean isSameItemSameComponentsIgnoringDurability(ItemStack stack1, ItemStack stack2) {
        if (!stack1.is(stack2.getItem())) {
            return false;
        } else if (stack1.isEmpty() && stack2.isEmpty()) {
            return true;
        } else {
            PatchedDataComponentMap components1 = ((ItemStackAccessor) (Object) stack1).getComponents();
            PatchedDataComponentMap components2 = ((ItemStackAccessor) (Object) stack2).getComponents();
            if (Objects.equals(components1, components2)) return true;

            var patch1 = ((PatchedDataComponentMapAccessor) (Object) components1).getPatch();
            var patch2 = ((PatchedDataComponentMapAccessor) (Object) components2).getPatch();
            int otherComponents1 = patch1.size() - (patch1.containsKey(DataComponents.DAMAGE) ? 1 : 0);
            int otherComponents2 = patch2.size() - (patch2.containsKey(DataComponents.DAMAGE) ? 1 : 0);
            if (otherComponents1 != otherComponents2) return false;
            if (otherComponents1 == 0) return true;

            // Ignore damage while comparing the remaining patched components
            for (var entry : patch1.entrySet()) {
                if (entry.getKey() == DataComponents.DAMAGE) continue;
                if (!Objects.equals(entry.getValue(), patch2.get(entry.getKey()))) return false;
            }
            return true;
        }
    }
}
