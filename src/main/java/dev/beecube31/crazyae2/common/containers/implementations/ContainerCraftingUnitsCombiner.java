package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.slot.AppEngSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileCraftingUnitsCombiner;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Container for the crafting units combiner. 12 accelerator slots plus 12
 * storage slots; AE2 8.4.7's {@code SlotSemantic} is a fixed enum, so the
 * existing {@code MACHINE_INPUT} / {@code STORAGE} semantics are reused.
 */
public class ContainerCraftingUnitsCombiner extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerCraftingUnitsCombiner> TYPE = CrazyContainerTypeBuilder
            .<ContainerCraftingUnitsCombiner, TileCraftingUnitsCombiner>create(
                    ContainerCraftingUnitsCombiner::new, TileCraftingUnitsCombiner.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("block.crazyae.crafting_units_combiner"))
            .build("crafting_units_combiner");

    private final TileCraftingUnitsCombiner host;

    @GuiSync(0)
    public long storageBytes;

    @GuiSync(1)
    public int threads;

    public ContainerCraftingUnitsCombiner(ContainerType<ContainerCraftingUnitsCombiner> type, int id,
                                          PlayerInventory playerInventory, TileCraftingUnitsCombiner host) {
        super(type, id, playerInventory, host);
        this.host = host;

        for (int i = 0; i < host.getUnitSlots(); i++) {
            this.addSlot(new AppEngSlot(host.getAcceleratorsInv(), i), SlotSemantic.MACHINE_INPUT);
        }

        for (int i = 0; i < host.getUnitSlots(); i++) {
            this.addSlot(new AppEngSlot(host.getStorageInv(), i), SlotSemantic.STORAGE);
        }

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerCraftingUnitsCombiner(int id, PlayerInventory playerInventory, TileCraftingUnitsCombiner host) {
        this(Containers.CRAFTING_UNITS_COMBINER.get(), id, playerInventory, host);
    }

    public TileCraftingUnitsCombiner getHost() {
        return this.host;
    }

    @Override
    public void broadcastChanges() {
        if (this.isServer()) {
            this.storageBytes = this.host.getStorageBytesLong();
            this.threads = this.host.getAcceleratorThreads();
        }

        super.broadcastChanges();
    }
}
