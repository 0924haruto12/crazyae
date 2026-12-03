package dev.beecube31.crazyae2.common.tile.crafting;

import appeng.tile.crafting.CraftingTileEntity;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingAccelerator;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.common.interfaces.crafting.ILongStorageProvider;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;

/**
 * Co-processing tile for one of CrazyAE's high-throughput accelerators. The
 * thread count is read from the owning block type and aggregated by
 * {@code MixinCraftingCPUCluster} using a saturating {@code int} counter.
 */
public class TileCrazyCraftingAccelerator extends CraftingTileEntity implements ILongStorageProvider {

    public TileCrazyCraftingAccelerator() {
        super(TileEntities.CRAZY_CRAFTING_ACCELERATOR.get());
    }

    private CrazyAECraftingUnitType getUnitType() {
        if (this.getLevel() == null) {
            return null;
        }
        final BlockState state = this.getBlockState();
        if (state != null && state.getBlock() instanceof BlockCrazyCraftingAccelerator) {
            return ((BlockCrazyCraftingAccelerator) state.getBlock()).getUnitType();
        }
        return null;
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
    public boolean isStorage() {
        return false;
    }

    @Override
    public boolean isAccelerator() {
        return true;
    }

    @Override
    public int getStorageBytes() {
        return 0;
    }

    @Override
    public long getStorageBytesLong() {
        return 0L;
    }

    @Override
    public int getAcceleratorThreads() {
        final CrazyAECraftingUnitType type = this.getUnitType();
        return type == null ? 0 : type.getAcceleratorThreads();
    }
}
