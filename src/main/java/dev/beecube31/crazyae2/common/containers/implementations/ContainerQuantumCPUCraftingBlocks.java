package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Secondary quantum CPU view showing the 18 crafting unit slots (co-processors
 * and crafting storages). Reached from the pattern GUI through
 * {@code PacketSwitchGuis}; the back button switches back.
 */
public class ContainerQuantumCPUCraftingBlocks extends ContainerCraftingUnitsCombiner {

    public static final ContainerType<ContainerQuantumCPUCraftingBlocks> TYPE = CrazyContainerTypeBuilder
            .<ContainerQuantumCPUCraftingBlocks, TileQuantumCPU>create(
                    ContainerQuantumCPUCraftingBlocks::new, TileQuantumCPU.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("block.crazyae.quantum_cpu"))
            .build("quantum_cpu_crafting_blocks");

    private final TileQuantumCPU quantumCpu;

    public ContainerQuantumCPUCraftingBlocks(ContainerType<?> type, int id, PlayerInventory playerInventory,
                                             TileQuantumCPU host) {
        super(type, id, playerInventory, host);
        this.quantumCpu = host;
    }

    public ContainerQuantumCPUCraftingBlocks(int id, PlayerInventory playerInventory, TileQuantumCPU host) {
        this(Containers.QUANTUM_CPU_CRAFTING_BLOCKS.get(), id, playerInventory, host);
    }

    @Override
    public TileQuantumCPU getHost() {
        return this.quantumCpu;
    }
}
