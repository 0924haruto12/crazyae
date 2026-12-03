package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.interfaces.IProgressProvider;
import appeng.container.slot.AppEngSlot;
import appeng.container.slot.OutputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileBigCrystalCharger;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the improved crystal charger: 18 input, 18 output and 5
 * upgrade slots.
 */
public class ContainerBigCrystalCharger extends CrazyAEBaseContainer implements IProgressProvider {
    public static final int MAX_PROGRESS = 100;

    public static final ContainerType<ContainerBigCrystalCharger> TYPE = CrazyContainerTypeBuilder
            .<ContainerBigCrystalCharger, TileBigCrystalCharger>create(ContainerBigCrystalCharger::new,
                    TileBigCrystalCharger.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.improved_crystal_charger"))
            .build("improved_crystal_charger");

    private final TileBigCrystalCharger host;

    @GuiSync(4)
    public int progress = 0;

    public ContainerBigCrystalCharger(ContainerType<ContainerBigCrystalCharger> type, int id,
                                      PlayerInventory playerInventory, TileBigCrystalCharger host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler input = host.getInputInventory();
        IItemHandler output = host.getOutputInventory();

        for (int i = 0; i < TileBigCrystalCharger.SLOTS; i++) {
            this.addSlot(new AppEngSlot(input, i), SlotSemantic.MACHINE_INPUT);
        }

        for (int i = 0; i < TileBigCrystalCharger.SLOTS; i++) {
            this.addSlot(new OutputSlot(output, i, null), SlotSemantic.MACHINE_OUTPUT);
        }

        this.setupUpgrades(host.getUpgrades(), TileBigCrystalCharger.UPGRADE_SLOTS);
        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerBigCrystalCharger(int id, PlayerInventory playerInventory, TileBigCrystalCharger host) {
        this(Containers.IMPROVED_CRYSTAL_CHARGER.get(), id, playerInventory, host);
    }

    public TileBigCrystalCharger getHost() {
        return this.host;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);
        if (this.isServer()) {
            this.progress = this.host.getProgress();
        }
        super.broadcastChanges();
    }

    @Override
    public int getCurrentProgress() {
        return this.progress;
    }

    @Override
    public int getMaxProgress() {
        return MAX_PROGRESS;
    }
}
