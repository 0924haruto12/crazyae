package dev.beecube31.crazyae2.common.blocks.crafting;

import appeng.block.crafting.CraftingStorageBlock;
import appeng.block.crafting.AbstractCraftingUnitBlock.CraftingUnitType;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.common.tile.crafting.TileCrazyCraftingStorage;

/**
 * One of CrazyAE's long-capacity crafting storage blocks. The {@code type}
 * property passed to AE2 is a dummy ({@code STORAGE_64K}); the real capacity is
 * carried by {@link #getUnitType()} and read back by the tile entity.
 */
public class BlockCrazyCraftingStorage extends CraftingStorageBlock {
    private final CrazyAECraftingUnitType type;

    public BlockCrazyCraftingStorage(CrazyAECraftingUnitType type) {
        super(appeng.block.AEBaseBlock.defaultProps(net.minecraft.block.material.Material.METAL),
                CraftingUnitType.STORAGE_64K);
        this.type = type;
        this.setTileEntity(appeng.tile.crafting.CraftingStorageTileEntity.class, TileCrazyCraftingStorage::new);
    }

    public CrazyAECraftingUnitType getUnitType() {
        return this.type;
    }

    public long getStorageBytes() {
        return this.type.getStorageBytes();
    }
}
