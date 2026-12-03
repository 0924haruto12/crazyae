package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.container.SlotSemantic;
import appeng.container.slot.AppEngSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Container for the quantum CPU pattern page. All 1024 pattern slots are
 * present; the GUI only positions the 64 slots of the active page and hides
 * the rest off-screen.
 */
public class ContainerQuantumCPU extends CrazyAEBaseContainer {
    public static final int COLS = 8;
    public static final int ROWS = 8;
    public static final int SLOTS_PER_PAGE = COLS * ROWS;
    public static final int PAGES = (TileQuantumCPU.PATTERN_SLOTS + SLOTS_PER_PAGE - 1) / SLOTS_PER_PAGE;

    public static final ContainerType<ContainerQuantumCPU> TYPE = CrazyContainerTypeBuilder
            .<ContainerQuantumCPU, TileQuantumCPU>create(ContainerQuantumCPU::new, TileQuantumCPU.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("block.crazyae.quantum_cpu"))
            .build("quantum_cpu");

    private final TileQuantumCPU host;

    public ContainerQuantumCPU(ContainerType<?> type, int id, PlayerInventory playerInventory, TileQuantumCPU host) {
        super(type, id, playerInventory, host);
        this.host = host;

        for (int i = 0; i < host.getPatternsInv().getSlots(); i++) {
            this.addSlot(new AppEngSlot(host.getPatternsInv(), i), SlotSemantic.ENCODED_PATTERN);
        }

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerQuantumCPU(int id, PlayerInventory playerInventory, TileQuantumCPU host) {
        this(Containers.QUANTUM_CPU.get(), id, playerInventory, host);
    }

    public TileQuantumCPU getQuantumCpu() {
        return this.host;
    }
}
