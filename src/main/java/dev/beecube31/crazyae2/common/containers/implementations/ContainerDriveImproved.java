package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.container.SlotSemantic;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.storage.TileImprovedDrive;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the 35 slot improved drive. AE2 only ships a single
 * {@code STORAGE_CELL} slot semantic, so the three visual column groups reuse
 * the existing {@code STORAGE_CELL}, {@code STORAGE} and {@code VIEW_CELL}
 * semantics to give each group its own grid position.
 */
public class ContainerDriveImproved extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerDriveImproved> TYPE = CrazyContainerTypeBuilder
            .<ContainerDriveImproved, TileImprovedDrive>create(ContainerDriveImproved::new, TileImprovedDrive.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.improved_drive"))
            .build("improved_drive");

    private final TileImprovedDrive host;

    public ContainerDriveImproved(ContainerType<ContainerDriveImproved> type, int id, PlayerInventory playerInventory,
                                  TileImprovedDrive host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler cells = host.getInternalInventory();

        // 3 columns x 5 rows
        for (int i = 0; i < 15; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.STORAGE_CELLS, cells, i),
                    SlotSemantic.STORAGE_CELL);
        }

        // 2 columns x 5 rows
        for (int i = 15; i < 25; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.STORAGE_CELLS, cells, i),
                    SlotSemantic.STORAGE);
        }

        // 2 columns x 5 rows
        for (int i = 25; i < TileImprovedDrive.CELL_COUNT; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.STORAGE_CELLS, cells, i),
                    SlotSemantic.VIEW_CELL);
        }

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerDriveImproved(int id, PlayerInventory playerInventory, TileImprovedDrive host) {
        this(Containers.IMPROVED_DRIVE.get(), id, playerInventory, host);
    }

    public TileImprovedDrive getHost() {
        return this.host;
    }
}
