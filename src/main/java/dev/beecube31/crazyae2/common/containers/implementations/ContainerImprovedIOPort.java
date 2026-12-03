package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.FullnessMode;
import appeng.api.config.OperationMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.SecurityPermissions;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.slot.OutputSlot;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileImprovedIOPort;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the improved IO port. Exposes the import/export settings and
 * the player/upgrade slots.
 */
public class ContainerImprovedIOPort extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerImprovedIOPort> TYPE = CrazyContainerTypeBuilder
            .<ContainerImprovedIOPort, TileImprovedIOPort>create(ContainerImprovedIOPort::new,
                    TileImprovedIOPort.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.improved_io_port"))
            .build("improved_io_port");

    private final TileImprovedIOPort host;

    @GuiSync(2)
    public FullnessMode fullMode = FullnessMode.EMPTY;
    @GuiSync(3)
    public OperationMode operationMode = OperationMode.EMPTY;
    @GuiSync(4)
    public RedstoneMode redstoneMode = RedstoneMode.IGNORE;

    public ContainerImprovedIOPort(ContainerType<ContainerImprovedIOPort> type, int id,
                                   PlayerInventory playerInventory, TileImprovedIOPort host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler cells = host.getInventoryByName("cells");

        for (int i = 0; i < TileImprovedIOPort.CELL_SLOTS; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.STORAGE_CELLS, cells, i),
                    SlotSemantic.MACHINE_INPUT);
        }

        for (int i = 0; i < TileImprovedIOPort.CELL_SLOTS; i++) {
            this.addSlot(new OutputSlot(cells, TileImprovedIOPort.CELL_SLOTS + i,
                    RestrictedInputSlot.PlacableItemType.STORAGE_CELLS.icon), SlotSemantic.MACHINE_OUTPUT);
        }

        this.setupUpgrades(host.getInventoryByName("upgrades"), TileImprovedIOPort.UPGRADE_SLOTS);
        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerImprovedIOPort(int id, PlayerInventory playerInventory, TileImprovedIOPort host) {
        this(Containers.IMPROVED_IO_PORT.get(), id, playerInventory, host);
    }

    public TileImprovedIOPort getHost() {
        return this.host;
    }

    public FullnessMode getFullMode() {
        return this.fullMode;
    }

    public OperationMode getOperationMode() {
        return this.operationMode;
    }

    public RedstoneMode getRedstoneMode() {
        return this.redstoneMode;
    }

    public boolean hasUpgrade(Upgrades upgrade) {
        return this.host.getInstalledUpgrades(upgrade) > 0;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);

        if (this.isServer()) {
            this.fullMode = (FullnessMode) this.host.getConfigManager().getSetting(Settings.FULLNESS_MODE);
            this.operationMode = (OperationMode) this.host.getConfigManager().getSetting(Settings.OPERATION_MODE);
            this.redstoneMode = (RedstoneMode) this.host.getConfigManager()
                    .getSetting(Settings.REDSTONE_CONTROLLED);
        }

        super.broadcastChanges();
    }
}
