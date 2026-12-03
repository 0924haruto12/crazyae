package dev.beecube31.crazyae2.common.blocks.crafting;

import appeng.tile.crafting.CraftingStorageTileEntity;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import net.minecraft.inventory.container.ContainerType;

/**
 * Quantum crafting CPU block. It reuses the combiner's behaviour (right-click
 * opens a GUI, standalone cluster) but swaps in a distinct tile entity type and
 * the 1024-pattern quantum GUI.
 */
public class BlockQuantumCPU extends BlockCraftingUnitsCombiner {

    public BlockQuantumCPU() {
        super();
        this.setTileEntity(CraftingStorageTileEntity.class, TileQuantumCPU::new);
    }

    @Override
    protected ContainerType<?> getContainerType() {
        return Containers.QUANTUM_CPU.get();
    }
}
