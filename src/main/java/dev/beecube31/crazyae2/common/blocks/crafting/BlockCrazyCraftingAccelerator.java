package dev.beecube31.crazyae2.common.blocks.crafting;

import appeng.block.crafting.CraftingUnitBlock;
import appeng.block.crafting.AbstractCraftingUnitBlock.CraftingUnitType;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.common.tile.crafting.TileCrazyCraftingAccelerator;

/**
 * One of CrazyAE's high-throughput crafting co-processing units. AE2's block
 * type is set to {@code ACCELERATOR} so the standard crafting cube rendering
 * and multiblock checks accept it; the real thread count lives on
 * {@link #getUnitType()}.
 */
public class BlockCrazyCraftingAccelerator extends CraftingUnitBlock {
    private final CrazyAECraftingUnitType type;

    public BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType type) {
        super(appeng.block.AEBaseBlock.defaultProps(net.minecraft.block.material.Material.METAL),
                CraftingUnitType.ACCELERATOR);
        this.type = type;
        this.setTileEntity(appeng.tile.crafting.CraftingTileEntity.class, TileCrazyCraftingAccelerator::new);
    }

    public CrazyAECraftingUnitType getUnitType() {
        return this.type;
    }

    public int getThreads() {
        return this.type.getAcceleratorThreads();
    }
}
