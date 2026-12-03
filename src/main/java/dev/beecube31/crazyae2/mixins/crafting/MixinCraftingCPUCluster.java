package dev.beecube31.crazyae2.mixins.crafting;

import appeng.api.networking.crafting.CraftingItemList;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.core.Api;
import appeng.me.cache.CraftingGridCache;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.me.helpers.MachineSource;
import appeng.tile.crafting.CraftingTileEntity;
import dev.beecube31.crazyae2.common.crafting.QuantumBatchExecutor;
import dev.beecube31.crazyae2.common.interfaces.crafting.ILongStorageProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Adds long-capable storage and co-processor accounting to AE2's crafting CPU
 * cluster.
 *
 * <p>{@code availableStorage} is already a {@code long} in AE2, but
 * {@code addTile} narrows each storage block through
 * {@code getStorageBytes():int}. CrazyAE units expose their real capacity via
 * {@link ILongStorageProvider}, so they are handled here instead.</p>
 *
 * <p>{@code prepareElapsedTime} also accumulates the job size in an
 * {@code int}; jobs larger than 2.1B items would wrap. The replacement keeps
 * the accumulation in a {@code long}.</p>
 */
@Mixin(value = CraftingCPUCluster.class, remap = false)
public abstract class MixinCraftingCPUCluster {

    @Shadow
    @Final
    private List<CraftingTileEntity> tiles;

    @Shadow
    @Final
    private List<CraftingTileEntity> storage;

    @Shadow
    private MachineSource machineSrc;

    @Shadow
    private long availableStorage;

    @Shadow
    private int accelerator;

    @Shadow
    private long startItemCount;

    @Shadow
    private long remainingItemCount;

    @Shadow
    private long lastTime;

    @Shadow
    private long elapsedTime;

    @Unique
    private boolean crazyae$longCpu;

    @Inject(method = "addTile(Lappeng/tile/crafting/CraftingTileEntity;)V", at = @At("HEAD"), cancellable = true)
    private void crazyae$addLongTile(CraftingTileEntity te, CallbackInfo ci) {
        if (!(te instanceof ILongStorageProvider)) {
            return;
        }

        final ILongStorageProvider provider = (ILongStorageProvider) te;
        this.crazyae$longCpu = true;

        if (this.machineSrc == null || te.isCoreBlock()) {
            this.machineSrc = new MachineSource(te);
        }

        te.setCoreBlock(false);
        te.saveChanges();
        this.tiles.add(0, te);

        final long bytes = provider.getStorageBytesLong();
        if (bytes > 0) {
            this.availableStorage = saturatedAdd(this.availableStorage, bytes);
            this.storage.add(te);
        }

        final int threads = provider.getAcceleratorThreads();
        if (threads > 0) {
            final long sum = (long) this.accelerator + (long) threads;
            this.accelerator = (int) Math.min(Integer.MAX_VALUE - 1L, sum);
        }

        ci.cancel();
    }

    @Inject(method = "executeCrafting(Lappeng/api/networking/energy/IEnergyGrid;Lappeng/me/cache/CraftingGridCache;)V",
            at = @At("HEAD"), cancellable = true)
    private void crazyae$executeQuantumBatch(IEnergyGrid energyGrid, CraftingGridCache craftingGrid, CallbackInfo ci) {
        final CraftingCPUCluster cluster = (CraftingCPUCluster) (Object) this;
        final int used = QuantumBatchExecutor.execute(cluster, energyGrid, craftingGrid);

        if (used > 0 || QuantumBatchExecutor.isBudgetExhausted(cluster)) {
            // The batch already consumed the inputs and produced the outputs.
            // Skipping the vanilla single-craft loop is what makes the quantum
            // CPU fast; the budget check also stops the outer crafting loop so
            // a CPU with millions of co-processors cannot run unbounded.
            ci.cancel();
        }
    }

    @Inject(method = "prepareElapsedTime()V", at = @At("HEAD"), cancellable = true)
    private void crazyae$prepareElapsedTime(CallbackInfo ci) {
        if (!this.crazyae$longCpu) {
            return;
        }

        this.lastTime = System.nanoTime();
        this.elapsedTime = 0L;

        final IItemList<IAEItemStack> list = Api.instance().storage()
                .<IAEItemStack, IItemStorageChannel>getStorageChannel(IItemStorageChannel.class)
                .createList();
        final CraftingCPUCluster cluster = (CraftingCPUCluster) (Object) this;
        cluster.getListOfItem(list, CraftingItemList.ACTIVE);
        cluster.getListOfItem(list, CraftingItemList.PENDING);

        long itemCount = 0L;
        for (final IAEItemStack stack : list) {
            itemCount = saturatedAdd(itemCount, stack.getStackSize());
        }

        this.startItemCount = itemCount;
        this.remainingItemCount = itemCount;
        ci.cancel();
    }

    @Unique
    private static long saturatedAdd(long a, long b) {
        final long result = a + b;
        return ((a ^ result) & (b ^ result)) < 0 ? Long.MAX_VALUE : result;
    }
}
