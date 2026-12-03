package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.CondenserOutput;
import appeng.api.config.SecurityPermissions;
import appeng.api.config.Settings;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.interfaces.IProgressProvider;
import appeng.container.slot.OutputSlot;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.misc.TileImprovedCondenser;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the improved condenser. The 25 input slots are laid out as a
 * 5x5 grid by splitting them over the {@code MACHINE_INPUT} (3 columns) and
 * {@code STORAGE} (2 columns) semantics.
 */
public class ContainerImprovedCondenser extends CrazyAEBaseContainer implements IProgressProvider {
    private final TileImprovedCondenser host;

    @GuiSync(0)
    public long requiredEnergy = 0L;
    @GuiSync(1)
    public long storedPower = 0L;
    @GuiSync(2)
    public CondenserOutput output = CondenserOutput.TRASH;

    public static final ContainerType<ContainerImprovedCondenser> TYPE = CrazyContainerTypeBuilder
            .<ContainerImprovedCondenser, TileImprovedCondenser>create(ContainerImprovedCondenser::new,
                    TileImprovedCondenser.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.improved_condenser"))
            .build("improved_condenser");

    public ContainerImprovedCondenser(ContainerType<ContainerImprovedCondenser> type, int id,
                                      PlayerInventory playerInventory, TileImprovedCondenser host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler inv = host.getInternalInventory();

        for (int i = 0; i < 15; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.TRASH, inv, i),
                    SlotSemantic.MACHINE_INPUT);
        }

        for (int i = 15; i < TileImprovedCondenser.INPUT_SLOTS; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.TRASH, inv, i),
                    SlotSemantic.STORAGE);
        }

        int slot = TileImprovedCondenser.INPUT_SLOTS;
        for (int i = 0; i < TileImprovedCondenser.OUTPUT_SLOTS; i++) {
            this.addSlot(new OutputSlot(inv, slot++, null), SlotSemantic.MACHINE_OUTPUT);
        }

        this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.STORAGE_COMPONENT, inv, slot)
                .setStackLimit(1), SlotSemantic.STORAGE_CELL);

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerImprovedCondenser(int id, PlayerInventory playerInventory, TileImprovedCondenser host) {
        this(Containers.IMPROVED_CONDENSER.get(), id, playerInventory, host);
    }

    public TileImprovedCondenser getHost() {
        return this.host;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);

        if (this.isServer()) {
            double maxStorage = this.host.getStorage();
            double required = this.host.getRequiredPower();
            double max = required <= 0.0D ? maxStorage : Math.min(required, maxStorage);
            double current = Math.min(this.host.getStoredPower(), max);

            if (max > Integer.MAX_VALUE) {
                current = current / max * Integer.MAX_VALUE;
                max = Integer.MAX_VALUE;
            }

            this.requiredEnergy = (long) max;
            this.storedPower = (long) current;
            this.output = (CondenserOutput) this.host.getConfigManager().getSetting(Settings.CONDENSER_OUTPUT);
        }

        super.broadcastChanges();
    }

    @Override
    public int getCurrentProgress() {
        return (int) this.storedPower;
    }

    @Override
    public int getMaxProgress() {
        return (int) this.requiredEnergy;
    }

    public CondenserOutput getOutput() {
        return this.output;
    }
}
