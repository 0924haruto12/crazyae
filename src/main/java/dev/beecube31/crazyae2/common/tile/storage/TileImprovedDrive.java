package dev.beecube31.crazyae2.common.tile.storage;

import appeng.api.implementations.tiles.IChestOrDrive;
import appeng.api.networking.GridFlags;
import appeng.api.networking.events.MENetworkCellArrayUpdate;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.storage.IMEInventoryHandler;
import appeng.api.storage.IStorageChannel;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ICellInventory;
import appeng.api.storage.cells.ICellInventoryHandler;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.core.Api;
import appeng.helpers.IPriorityHost;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.me.storage.DriveWatcher;
import appeng.tile.grid.AENetworkInvTileEntity;
import appeng.tile.inventory.AppEngCellInventory;
import appeng.util.Platform;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * 35 slot ME drive. The layout (3 + 2 + 2 columns) mirrors the improved drive
 * GUI, and the cell handling logic follows AE2's {@code DriveTileEntity} with
 * additional client-side state syncing for the higher slot count.
 */
public class TileImprovedDrive extends AENetworkInvTileEntity implements IChestOrDrive, IPriorityHost {
    public static final int CELL_COUNT = 35;

    private final AppEngCellInventory inv = new AppEngCellInventory(this, CELL_COUNT);
    private final ICellHandler[] handlersBySlot = new ICellHandler[CELL_COUNT];
    private final DriveWatcher<IAEItemStack>[] invBySlot = new DriveWatcher[CELL_COUNT];
    private final IActionSource mySrc;
    private final Item[] cellItems = new Item[CELL_COUNT];
    private final CellState[] clientCellStates = new CellState[CELL_COUNT];
    private Map<IStorageChannel<? extends IAEStack<?>>, List<IMEInventoryHandler>> inventoryHandlers;
    private boolean isCached = false;
    private boolean wasActive = false;
    private boolean clientActive = false;
    private int priority = 0;

    public TileImprovedDrive() {
        super(TileEntities.IMPROVED_DRIVE.get());
        this.mySrc = new MachineSource(this);
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.inv.setFilter(new CellValidInventoryFilter());
        this.inventoryHandlers = new IdentityHashMap<>();

        for (int i = 0; i < CELL_COUNT; i++) {
            this.clientCellStates[i] = CellState.ABSENT;
        }
    }

    @Override
    public void setOrientation(Direction inForward, Direction inUp) {
        super.setOrientation(inForward, inUp);
        this.getProxy().setValidSides(EnumSet.complementOf(EnumSet.of(inForward)));
    }

    @Override
    protected void writeToStream(PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeBoolean(this.getProxy().isActive());

        for (int i = 0; i < CELL_COUNT; i++) {
            data.writeByte(this.getCellStatus(i).ordinal());
        }

        this.writeCellItemIds(data);
    }

    private void writeCellItemIds(PacketBuffer data) {
        List<ResourceLocation> ids = new ArrayList<>(CELL_COUNT);
        byte[] lookup = new byte[CELL_COUNT];

        for (int i = 0; i < CELL_COUNT; i++) {
            Item item = this.getCellItem(i);
            ResourceLocation id = item == null ? null : ForgeRegistries.ITEMS.getKey(item);
            if (id == null) {
                continue;
            }

            int index = ids.indexOf(id);
            if (index == -1) {
                ids.add(id);
                lookup[i] = (byte) ids.size();
            } else {
                lookup[i] = (byte) (index + 1);
            }
        }

        data.writeByte(ids.size());
        for (ResourceLocation id : ids) {
            data.writeResourceLocation(id);
        }
        for (int i = 0; i < CELL_COUNT; i++) {
            data.writeByte(lookup[i]);
        }
    }

    @Override
    protected boolean readFromStream(PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);

        boolean active = data.readBoolean();
        if (this.clientActive != active) {
            this.clientActive = active;
            changed = true;
        }

        CellState[] states = CellState.values();
        for (int i = 0; i < CELL_COUNT; i++) {
            int ordinal = data.readUnsignedByte();
            CellState state = states[Math.min(ordinal, states.length - 1)];
            if (this.clientCellStates[i] != state) {
                this.clientCellStates[i] = state;
                changed = true;
            }
        }

        changed |= this.readCellItemIds(data);
        return changed;
    }

    private boolean readCellItemIds(PacketBuffer data) {
        int uniqueCount = data.readByte();
        ResourceLocation[] uniqueIds = new ResourceLocation[uniqueCount];
        for (int i = 0; i < uniqueCount; i++) {
            uniqueIds[i] = data.readResourceLocation();
        }

        boolean changed = false;
        for (int i = 0; i < CELL_COUNT; i++) {
            byte lookup = data.readByte();
            Item item = null;
            if (lookup > 0) {
                item = ForgeRegistries.ITEMS.getValue(uniqueIds[lookup - 1]);
            }

            if (this.cellItems[i] != item) {
                this.cellItems[i] = item;
                changed = true;
            }
        }

        return changed;
    }

    @Override
    public int getCellCount() {
        return CELL_COUNT;
    }

    @Nullable
    @Override
    public Item getCellItem(int slot) {
        if (this.level != null && !this.level.isClientSide()) {
            ItemStack stack = this.inv.getStackInSlot(slot);
            return stack.isEmpty() ? null : stack.getItem();
        }
        return this.cellItems[slot];
    }

    @Override
    public CellState getCellStatus(int slot) {
        if (this.isRemote()) {
            return this.clientCellStates[slot];
        }

        DriveWatcher<IAEItemStack> handler = this.invBySlot[slot];
        return handler == null ? CellState.ABSENT : handler.getStatus();
    }

    @Override
    public boolean isPowered() {
        return this.isRemote() ? this.clientActive : this.getProxy().isActive();
    }

    @Override
    public boolean isCellBlinking(int slot) {
        return false;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.isCached = false;
        this.priority = data.getInt("priority");
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        data.putInt("priority", this.priority);
        return data;
    }

    @MENetworkEventSubscribe
    public void powerRender(MENetworkPowerStatusChange change) {
        this.recalculateDisplay();
    }

    @MENetworkEventSubscribe
    public void channelRender(MENetworkChannelsChanged change) {
        this.recalculateDisplay();
    }

    private void recalculateDisplay() {
        boolean active = this.getProxy().isActive();
        if (this.wasActive != active) {
            this.wasActive = active;

            try {
                this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
            } catch (GridAccessException ignored) {
            }

            this.markForUpdate();
        }
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.SMART;
    }

    @Nonnull
    @Override
    public DimensionalCoord getLocation() {
        return new DimensionalCoord(this);
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.inv;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (this.isCached) {
            this.isCached = false;
            this.updateState();
        }

        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
            IStorageGrid storage = this.getProxy().getStorage();
            Platform.postChanges(storage, removed, added, this.mySrc);
        } catch (GridAccessException ignored) {
        }

        this.markForUpdate();
    }

    private void updateState() {
        if (this.isCached) {
            return;
        }

        Collection<IStorageChannel<? extends IAEStack<?>>> channels = Api.instance().storage().storageChannels();
        for (IStorageChannel<? extends IAEStack<?>> channel : channels) {
            this.inventoryHandlers.put(channel, new ArrayList<>(CELL_COUNT));
        }

        double power = 2.0;
        for (int slot = 0; slot < this.inv.getSlots(); slot++) {
            ItemStack stack = this.inv.getStackInSlot(slot);
            this.invBySlot[slot] = null;
            this.handlersBySlot[slot] = null;

            if (stack.isEmpty()) {
                continue;
            }

            ICellHandler handler = Api.instance().registries().cell().getHandler(stack);
            this.handlersBySlot[slot] = handler;
            if (handler == null) {
                continue;
            }

            for (IStorageChannel<? extends IAEStack<?>> channel : channels) {
                ICellInventoryHandler cell = handler.getCellInventory(stack, this, channel);
                if (cell == null) {
                    continue;
                }

                this.inv.setHandler(slot, cell);
                power += handler.cellIdleDrain(stack, cell);

                DriveWatcher<IAEItemStack> watcher = new DriveWatcher<>(cell, stack, handler, this);
                watcher.setPriority(this.priority);
                this.invBySlot[slot] = watcher;
                this.inventoryHandlers.get(channel).add(watcher);
                break;
            }
        }

        this.getProxy().setIdlePowerUsage(power);
        this.isCached = true;
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateState();
    }

    @Override
    public List<IMEInventoryHandler> getCellArray(IStorageChannel channel) {
        if (!this.getProxy().isActive()) {
            return Collections.emptyList();
        }

        this.updateState();
        List<IMEInventoryHandler> handlers = this.inventoryHandlers.get(channel);
        return handlers == null ? Collections.emptyList() : handlers;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public void setPriority(int newValue) {
        this.priority = newValue;
        this.saveChanges();
        this.isCached = false;
        this.updateState();

        try {
            this.getProxy().getGrid().postEvent(new MENetworkCellArrayUpdate());
        } catch (GridAccessException ignored) {
        }
    }

    @Override
    public void blinkCell(int slot) {
        this.recalculateDisplay();
        this.markForUpdate();
    }

    @Override
    public void saveChanges(@Nullable ICellInventory<?> cellInventory) {
        if (this.level != null) {
            this.level.blockEntityChanged(this.worldPosition, this);
        }
    }

    @Override
    public ItemStack getItemStackRepresentation() {
        return new ItemStack(Blocks.IMPROVED_DRIVE.get());
    }

    @Override
    public ContainerType<?> getContainerType() {
        return Containers.IMPROVED_DRIVE.get();
    }

    private class CellValidInventoryFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return !stack.isEmpty() && Api.instance().registries().cell().isCellHandled(stack);
        }
    }
}
