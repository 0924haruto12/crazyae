package dev.beecube31.crazyae2.mixins.crafting;

import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * AE2's {@code addBlockEntity} calls {@code getAcceleratorThreads()} three times:
 * ordinal 0 is the {@code > 0} check, ordinal 1 is compared against the 16-thread cap,
 * and ordinal 2 is the value added to {@code accelerator}.
 * <p>
 * Other addons (e.g. ExpandedAE) {@code @Redirect} ordinal 1 to lift the cap, so this mixin must not
 * touch that call: the cap is lifted through the constant instead, and only the added value is
 * wrapped (chainable) to saturate the total and avoid int overflow with huge accelerators.
 */
@Mixin(value = CraftingCPUCluster.class, remap = false)
public abstract class MixinCraftingCPUCluster {

    @Unique
    private static final int CRAZYAE_MAX_THREADS = 1 << 30;

    @Shadow
    private int accelerator;

    @ModifyConstant(method = "addBlockEntity", constant = @Constant(intValue = 16))
    private int crazyae$unlimitedAcceleratorThreads(int original) {
        return Integer.MAX_VALUE;
    }

    @WrapOperation(method = "addBlockEntity",
            at = @At(value = "INVOKE", target = "Lappeng/blockentity/crafting/CraftingBlockEntity;getAcceleratorThreads()I", ordinal = 2))
    private int crazyae$saturatingThreads(CraftingBlockEntity te, Operation<Integer> original) {
        long threads = Math.max(0, original.call(te));
        return (int) Math.max(0, Math.min(threads, (long) CRAZYAE_MAX_THREADS - Math.max(0, this.accelerator)));
    }
}
