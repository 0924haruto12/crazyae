package dev.beecube31.crazyae2.common.tile.networking;

import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.events.MENetworkCraftingCpuChange;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.block.crafting.AbstractCraftingUnitBlock;
import appeng.me.cluster.MBCalculator;
import appeng.me.cluster.implementations.CraftingCPUCalculator;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.tile.crafting.CraftingStorageTileEntity;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.inv.IAEAppEngInventory;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingAccelerator;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingStorage;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCraftingUnitsCombiner;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.common.interfaces.crafting.ILongStorageProvider;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.EnumSet;
import java.util.List;

/**
 * Accepts CrazyAE (and regular AE2) crafting storage and co-processing units,
 * sums their storage bytes and threads, and exposes the result as a standalone
 * single-block crafting CPU.
 *
 * <p>The inventory contents are not part of the CPU multiblock; they are
 * aggregated by this tile, which then rebuilds its own one-block cluster so
 * that the network sees the combined capacity.</p>
 */
public class TileCraftingUnitsCombiner extends CraftingStorageTileEntity
        implements IAEAppEngInventory, IGridTickable, ILongStorageProvider {
    public static final int SLOTS = 12;
    private static final long MAX_THREADS = 1L << 30;

    private final int unitSlots;
    private final AppEngInternalInventory accelerators;
    private final AppEngInternalInventory storage;
    private final CraftingCPUCalculator ownCalc = new CraftingCPUCalculator(this);

    private long storageBytes;
    private int threads;
    private boolean recalculate = false;

    public TileCraftingUnitsCombiner() {
        this(TileEntities.CRAFTING_UNITS_COMBINER.get(), SLOTS, 1024.0);
    }

    protected TileCraftingUnitsCombiner(int unitSlots, double idlePower) {
        this(TileEntities.CRAFTING_UNITS_COMBINER.get(), unitSlots, idlePower);
    }

    protected TileCraftingUnitsCombiner(TileEntityType<?> type, int unitSlots, double idlePower) {
        super(type);
        this.unitSlots = unitSlots;
        this.accelerators = new AppEngInternalInventory(this, unitSlots, 64, new UnitFilter(true));
        this.storage = new AppEngInternalInventory(this, unitSlots, 64, new UnitFilter(false));
        this.getProxy().setIdlePowerUsage(idlePower);
        this.getProxy().setFlags(GridFlags.MULTIBLOCK, GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setValidSides(EnumSet.noneOf(Direction.class));
    }

    public int getUnitSlots() {
        return this.unitSlots;
    }

    public AppEngInternalInventory getAcceleratorsInv() {
        return this.accelerators;
    }

    public AppEngInternalInventory getStorageInv() {
        return this.storage;
    }

    protected boolean isClusterBusy() {
        final CraftingCPUCluster cluster = this.getCluster();
        return cluster != null && cluster.isBusy();
    }

    // ------------------------------------------------------------------
    // Aggregation
    // ------------------------------------------------------------------

    private static final class UnitInfo {
        private final long storageBytes;
        private final int threads;

        private UnitInfo(long storageBytes, int threads) {
            this.storageBytes = storageBytes;
            this.threads = threads;
        }
    }

    private static UnitInfo unitInfoOf(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
            return null;
        }

        final Block block = ((BlockItem) stack.getItem()).getBlock();

        if (block instanceof BlockCraftingUnitsCombiner) {
            // Never allow recursive nesting.
            return null;
        }

        if (block instanceof BlockCrazyCraftingStorage) {
            return new UnitInfo(((BlockCrazyCraftingStorage) block).getStorageBytes(), 0);
        }

        if (block instanceof BlockCrazyCraftingAccelerator) {
            return new UnitInfo(0, ((BlockCrazyCraftingAccelerator) block).getThreads());
        }

        if (block instanceof AbstractCraftingUnitBlock) {
            switch (((AbstractCraftingUnitBlock<?>) block).type) {
                case ACCELERATOR:
                    return new UnitInfo(0, 1);
                case STORAGE_1K:
                    return new UnitInfo(1024L, 0);
                case STORAGE_4K:
                    return new UnitInfo(4096L, 0);
                case STORAGE_16K:
                    return new UnitInfo(16384L, 0);
                case STORAGE_64K:
                    return new UnitInfo(65536L, 0);
                default:
                    return null;
            }
        }

        return null;
    }

    private void recalculate() {
        long bytes = 0L;
        long threadCount = 0L;

        for (final ItemStack stack : this.storage) {
            final UnitInfo info = unitInfoOf(stack);
            if (info != null) {
                bytes = saturatedAdd(bytes, saturatedMul(info.storageBytes, stack.getCount()));
            }
        }

        for (final ItemStack stack : this.accelerators) {
            final UnitInfo info = unitInfoOf(stack);
            if (info != null) {
                threadCount += (long) info.threads * (long) stack.getCount();
                if (threadCount > MAX_THREADS) {
                    threadCount = MAX_THREADS;
                }
            }
        }

        this.storageBytes = bytes;
        this.threads = (int) threadCount;
    }

    private static long saturatedAdd(long a, long b) {
        final long result = a + b;
        return ((a ^ result) & (b ^ result)) < 0 ? Long.MAX_VALUE : result;
    }

    private static long saturatedMul(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }

    @Override
    public int getStorageBytes() {
        return (int) Math.min(Integer.MAX_VALUE, this.storageBytes);
    }

    @Override
    public long getStorageBytesLong() {
        return this.storageBytes;
    }

    @Override
    public int getAcceleratorThreads() {
        return this.threads;
    }

    // ------------------------------------------------------------------
    // Cluster handling
    // ------------------------------------------------------------------

    @Override
    public void onReady() {
        // Deliberately does not call CraftingTileEntity#onReady: the combiner
        // must not run the 16x16x16 multiblock scan.
        this.getProxy().setVisualRepresentation(this.getItemFromTile(this));
        this.getProxy().onReady();
        this.rebuildCluster(false);
    }

    @Override
    public void updateMultiBlock(BlockPos changedPos) {
        // Standalone 1x1 cluster: neighbouring AE2 blocks do not affect it.
    }

    @Override
    protected ItemStack getItemFromTile(Object obj) {
        if (this.getLevel() == null) {
            return ItemStack.EMPTY;
        }
        final BlockState state = this.getBlockState();
        return state == null ? ItemStack.EMPTY : new ItemStack(state.getBlock());
    }

    @Override
    protected EnumSet<Direction> getConnections() {
        return EnumSet.noneOf(Direction.class);
    }

    public void rebuildCluster(boolean force) {
        final World world = this.getLevel();
        if (!(world instanceof ServerWorld) || this.isRemoved() || MBCalculator.isModificationInProgress()) {
            return;
        }

        final CraftingCPUCluster old = this.getCluster();
        if (old != null) {
            if (!force || old.isDestroyed()) {
                return;
            }

            final CompoundNBT tag = new CompoundNBT();
            old.writeToNBT(tag);
            this.setPreviousState(tag);
            this.setCoreBlock(true);
            old.destroy();
        }

        final BlockPos pos = this.getBlockPos();
        final CraftingCPUCluster cluster = this.ownCalc.createCluster(world, pos, pos);
        MBCalculator.setModificationInProgress(cluster);
        try {
            this.ownCalc.updateTiles(cluster, world, pos, pos);
            cluster.updateStatus(true);
        } finally {
            MBCalculator.setModificationInProgress(null);
        }

        final IGridNode node = this.getProxy().getNode();
        if (node != null && node.getGrid() != null) {
            node.getGrid().postEvent(new MENetworkCraftingCpuChange(node));
        }
    }

    // ------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(1, 1, false, false);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (this.getCluster() == null) {
            // The cluster may have been skipped in onReady while another
            // multiblock was being modified; retry once per tick.
            this.rebuildCluster(false);
        }

        if (this.recalculate) {
            final long oldBytes = this.storageBytes;
            final int oldThreads = this.threads;

            this.recalculate();
            this.saveChanges();

            if (oldBytes != this.storageBytes || oldThreads != this.threads) {
                this.rebuildCluster(true);
            }
        }

        this.recalculate = false;
        return TickRateModulation.SAME;
    }

    // ------------------------------------------------------------------
    // Inventory plumbing
    // ------------------------------------------------------------------

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        this.recalculate = true;
    }

    private class UnitFilter implements IAEItemFilter {
        private final boolean acceleratorSlots;

        private UnitFilter(boolean acceleratorSlots) {
            this.acceleratorSlots = acceleratorSlots;
        }

        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return !isClusterBusy();
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            if (isClusterBusy()) {
                return false;
            }

            final UnitInfo info = unitInfoOf(stack);
            if (info == null) {
                return false;
            }

            return this.acceleratorSlots ? info.threads > 0 : info.storageBytes > 0;
        }
    }

    // ------------------------------------------------------------------
    // Persistence / drops
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.accelerators.writeToNBT(data, "acceleratorsInv");
        this.storage.writeToNBT(data, "storageInv");
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        this.accelerators.readFromNBT(data, "acceleratorsInv");
        this.storage.readFromNBT(data, "storageInv");
        this.recalculate();
        super.load(state, data);
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (final ItemStack stack : this.accelerators) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
        for (final ItemStack stack : this.storage) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
