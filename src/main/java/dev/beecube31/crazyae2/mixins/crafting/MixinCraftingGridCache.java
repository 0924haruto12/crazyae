package dev.beecube31.crazyae2.mixins.crafting;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridHost;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.crafting.CraftingLink;
import appeng.me.cache.CraftingGridCache;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.tile.crafting.CraftingTileEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * AE2 8.4.7 only discovers crafting CPUs through an exact class lookup of
 * {@code CraftingStorageTileEntity}. CrazyAE's storage/accelerator tiles and
 * the standalone combiner are registered under their own concrete machine
 * classes, so they never show up in the CPU list without this pass.
 */
@Mixin(value = CraftingGridCache.class, remap = false)
public abstract class MixinCraftingGridCache {

    @Shadow
    @Final
    private IGrid grid;

    @Shadow
    @Final
    private Set<CraftingCPUCluster> craftingCPUClusters;

    @Shadow
    public abstract void addLink(CraftingLink link);

    @Inject(method = "updateCPUClusters()V", at = @At("TAIL"))
    private void crazyae$addCustomCpus(CallbackInfo ci) {
        for (final Class<? extends IGridHost> clazz : this.grid.getMachinesClasses()) {
            if (!CraftingTileEntity.class.isAssignableFrom(clazz)) {
                continue;
            }

            for (final IGridNode node : this.grid.getMachines(clazz)) {
                final IGridHost machine = node.getMachine();
                if (!(machine instanceof CraftingTileEntity)) {
                    continue;
                }

                final CraftingCPUCluster cluster = ((CraftingTileEntity) machine).getCluster();
                if (cluster == null) {
                    continue;
                }

                if (this.craftingCPUClusters.add(cluster)) {
                    final ICraftingLink link = cluster.getLastCraftingLink();
                    if (link instanceof CraftingLink) {
                        this.addLink((CraftingLink) link);
                    }
                }
            }
        }
    }
}
