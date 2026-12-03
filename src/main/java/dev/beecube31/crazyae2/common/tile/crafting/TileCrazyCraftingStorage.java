package dev.beecube31.crazyae2.common.tile.crafting;

import appeng.tile.crafting.CraftingStorageTileEntity;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingStorage;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.common.interfaces.crafting.ILongStorageProvider;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;

/**
 * Crafting storage tile for one of CrazyAE's long-capacity storage blocks.
 *
 * <p>AE2's own {@code getStorageBytes()} is an {@code int}, so it is
 * saturated at {@link Integer#MAX_VALUE}; the exact capacity is available
 * through {@link #getStorageBytesLong()} and is consumed by
 * {@code MixinCraftingCPUCluster}.</p>
 */
public class TileCrazyCraftingStorage extends CraftingStorageTileEntity implements ILongStorageProvider {

    public TileCrazyCraftingStorage() {
        super(TileEntities.CRAZY_CRAFTING_STORAGE.get());
    }

    private CrazyAECraftingUnitType getUnitType() {
        if (this.getLevel() == null) {
            return null;
        }
        final BlockState state = this.getBlockState();
        if (state != null && state.getBlock() instanceof BlockCrazyCraftingStorage) {
            return ((BlockCrazyCraftingStorage) state.getBlock()).getUnitType();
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
        return true;
    }

    @Override
    public boolean isAccelerator() {
        return false;
    }

    @Override
    public int getStorageBytes() {
        return (int) Math.min(Integer.MAX_VALUE, this.getStorageBytesLong());
    }

    @Override
    public long getStorageBytesLong() {
        final CrazyAECraftingUnitType type = this.getUnitType();
        return type == null ? 0L : type.getStorageBytes();
    }

    @Override
    public int getAcceleratorThreads() {
        return 0;
    }
}
