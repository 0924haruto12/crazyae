package dev.beecube31.crazyae2.mixins.crafting;

import appeng.me.cluster.implementations.CraftingCPUCalculator;
import dev.beecube31.crazyae2.common.tile.networking.TileCraftingUnitsCombiner;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps standalone CrazyAE CPUs (the crafting units combiner) out of the
 * regular 16x16x16 crafting multiblock scan. The combiner forms its own
 * one-block cluster in {@code TileCraftingUnitsCombiner#rebuildCluster}.
 *
 * <p>{@code isValidTile} alone is not enough: a combiner that happens to sit
 * inside the bounding box of surrounding crafting units would still be added
 * by {@code updateTiles}. Such a cluster is rejected outright instead.</p>
 */
@Mixin(value = CraftingCPUCalculator.class, remap = false)
public abstract class MixinCraftingCPUCalculator {

    @Inject(method = "isValidTile(Lnet/minecraft/tileentity/TileEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void crazyae$excludeCombiner(TileEntity te, CallbackInfoReturnable<Boolean> cir) {
        if (te instanceof TileCraftingUnitsCombiner) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "verifyInternalStructure(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;)Z",
            at = @At("HEAD"), cancellable = true)
    private void crazyae$rejectClusterContainingCombiner(World world, BlockPos min, BlockPos max,
                                                         CallbackInfoReturnable<Boolean> cir) {
        for (final BlockPos pos : BlockPos.betweenClosed(min, max)) {
            final TileEntity te = world.getBlockEntity(pos);
            if (te instanceof TileCraftingUnitsCombiner) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
