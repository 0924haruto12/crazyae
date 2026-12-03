package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.api.storage.data.IAEFluidStack;
import appeng.container.SlotSemantic;
import appeng.container.slot.FakeSlot;
import appeng.fluids.container.IFluidSyncContainer;
import appeng.fluids.helper.FluidSyncHelper;
import appeng.fluids.util.IAEFluidTank;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanBase;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanFluids;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.IContainerListener;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Container shared by all three trashcan variants. Items/fluids add 72 ghost
 * filter slots; energy trashcans only expose upgrade + player slots.
 */
public class ContainerTrashcan extends CrazyAEBaseContainer implements IFluidSyncContainer {
    public static final ContainerType<ContainerTrashcan> TYPE = CrazyContainerTypeBuilder
            .<ContainerTrashcan, TileTrashcanBase>create(ContainerTrashcan::new, TileTrashcanBase.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent(host.getKind().getTranslationKey()))
            .build("trashcan");

    private final TileTrashcanBase host;
    private final List<IContainerListener> trackedListeners = new ArrayList<>();
    private FluidSyncHelper fluidSync;

    public ContainerTrashcan(ContainerType<ContainerTrashcan> type, int id, PlayerInventory playerInventory,
                             TileTrashcanBase host) {
        super(type, id, playerInventory, host);
        this.host = host;

        if (host.getKind() == TrashcanType.ITEMS) {
            IItemHandler config = host.getInventoryByName("config");
            if (config != null) {
                for (int i = 0; i < TileTrashcanBase.CONFIG_SLOTS && i < config.getSlots(); i++) {
                    this.addSlot(new FakeSlot(config, i), SlotSemantic.CONFIG);
                }
            }
        } else if (host.getKind() == TrashcanType.FLUIDS && host instanceof TileTrashcanFluids) {
            this.fluidSync = new FluidSyncHelper(((TileTrashcanFluids) host).getConfig(), 0);
        }

        this.setupUpgrades(host.getUpgrades(), TileTrashcanBase.UPGRADE_SLOTS);
        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerTrashcan(int id, PlayerInventory playerInventory, TileTrashcanBase host) {
        this(Containers.TRASHCAN.get(), id, playerInventory, host);
    }

    public TileTrashcanBase getHost() {
        return this.host;
    }

    public TrashcanType getKind() {
        return this.host.getKind();
    }

    public IAEFluidTank getFluidConfigInventory() {
        return this.host instanceof TileTrashcanFluids ? ((TileTrashcanFluids) this.host).getConfig() : null;
    }

    @Override
    public void addSlotListener(IContainerListener listener) {
        super.addSlotListener(listener);
        this.trackedListeners.add(listener);
        if (this.fluidSync != null) {
            this.fluidSync.sendFull(Collections.singleton(listener));
        }
    }

    @Override
    public void removeSlotListener(IContainerListener listener) {
        super.removeSlotListener(listener);
        this.trackedListeners.remove(listener);
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);
        if (this.isServer() && this.fluidSync != null) {
            this.fluidSync.sendDiff(this.trackedListeners);
        }
        super.broadcastChanges();
    }

    @Override
    public void receiveFluidSlots(Map<Integer, IAEFluidStack> fluids) {
        if (this.fluidSync != null) {
            this.fluidSync.readPacket(fluids);
        }
    }
}
