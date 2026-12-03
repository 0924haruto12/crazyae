package dev.beecube31.crazyae2.common.tile.networking;

import appeng.api.config.Actionable;
import appeng.api.config.FullnessMode;
import appeng.api.config.OperationMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.config.YesNo;
import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.IStorageChannel;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IItemList;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.api.util.IConfigManager;
import appeng.core.Api;
import appeng.core.settings.TickRates;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.tile.grid.AENetworkInvTileEntity;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.IConfigManagerHost;
import appeng.util.InventoryAdaptor;
import appeng.util.Platform;
import appeng.util.helpers.ItemHandlerUtil;
import appeng.util.inv.AdaptorItemHandler;
import appeng.util.inv.InvOperation;
import appeng.util.inv.WrapperChainedItemHandler;
import appeng.util.inv.WrapperFilteredItemHandler;
import appeng.util.inv.filter.AEItemFilters;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * High throughput IO port. It keeps AE2's import/export logic but doubles the
 * cell slots, raises the base transfer rate and additionally scales with the
 * CrazyAE speed and stacks cards.
 */
public class TileImprovedIOPort extends AENetworkInvTileEntity
        implements IUpgradeableHost, IConfigManagerHost, IGridTickable {
    public static final int CELL_SLOTS = 12;
    public static final int UPGRADE_SLOTS = 3;

    private final ConfigManager manager;
    private final AppEngInternalInventory inputCells = new AppEngInternalInventory(this, CELL_SLOTS);
    private final AppEngInternalInventory outputCells = new AppEngInternalInventory(this, CELL_SLOTS);
    private final IItemHandler combinedInventory = new WrapperChainedItemHandler(this.inputCells, this.outputCells);
    private final IItemHandler inputCellsExt = new WrapperFilteredItemHandler(this.inputCells, AEItemFilters.INSERT_ONLY);
    private final IItemHandler outputCellsExt = new WrapperFilteredItemHandler(this.outputCells, AEItemFilters.EXTRACT_ONLY);
    private final CrazyUpgradeInventory upgrades;
    private final IActionSource mySrc;
    private YesNo lastRedstoneState;
    private ItemStack currentCell;
    private Map<IStorageChannel<?>, IMEInventory<?>> cachedInventories;
    private boolean clientActive = false;
    private boolean wasActive = false;

    public TileImprovedIOPort() {
        super(TileEntities.IMPROVED_IO_PORT.get());
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.manager = new ConfigManager(this);
        this.manager.registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.manager.registerSetting(Settings.FULLNESS_MODE, FullnessMode.EMPTY);
        this.manager.registerSetting(Settings.OPERATION_MODE, OperationMode.EMPTY);
        this.mySrc = new MachineSource(this);
        this.lastRedstoneState = YesNo.UNDECIDED;
        this.upgrades = new CrazyUpgradeInventory(this, UPGRADE_SLOTS);
        this.currentCell = ItemStack.EMPTY;
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.manager.writeToNBT(data);
        this.upgrades.writeToNBT(data, "upgrades");
        data.putInt("lastRedstoneState", this.lastRedstoneState.ordinal());
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.manager.readFromNBT(data);
        this.upgrades.readFromNBT(data, "upgrades");
        if (data.contains("lastRedstoneState")) {
            this.lastRedstoneState = YesNo.values()[data.getInt("lastRedstoneState")];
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

    public boolean isActive() {
        if (this.level != null && !this.level.isClientSide()) {
            return this.getProxy().isActive();
        }
        return this.clientActive;
    }

    @MENetworkEventSubscribe
    public void powerRender(MENetworkPowerStatusChange change) {
        this.updateVisualState();
    }

    @MENetworkEventSubscribe
    public void channelRender(MENetworkChannelsChanged change) {
        this.updateVisualState();
    }

    private void updateVisualState() {
        boolean active = this.getProxy().isActive();
        if (this.wasActive != active) {
            this.wasActive = active;
            this.markForUpdate();
        }
    }

    @Override
    protected void writeToStream(@Nonnull PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeBoolean(this.getProxy().isActive());
    }

    @Override
    protected boolean readFromStream(@Nonnull PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);
        boolean active = data.readBoolean();
        if (this.clientActive != active) {
            this.clientActive = active;
            changed = true;
        }
        return changed;
    }

    private void updateTask() {
        try {
            IGridNode node = this.getProxy().getNode();
            if (node == null) {
                return;
            }
            if (this.hasWork()) {
                this.getProxy().getTick().wakeDevice(node);
            } else {
                this.getProxy().getTick().sleepDevice(node);
            }
        } catch (GridAccessException ignored) {
        }
    }

    public void updateRedstoneState() {
        if (this.level == null) {
            return;
        }

        YesNo currentState = this.level.getBestNeighborSignal(this.worldPosition) != 0 ? YesNo.YES : YesNo.NO;
        if (this.lastRedstoneState != currentState) {
            this.lastRedstoneState = currentState;
            this.updateTask();
        }
    }

    private boolean getRedstoneState() {
        if (this.lastRedstoneState == YesNo.UNDECIDED) {
            this.updateRedstoneState();
        }
        return this.lastRedstoneState == YesNo.YES;
    }

    private boolean isEnabled() {
        if (this.upgrades.getInstalledUpgrades(Upgrades.REDSTONE) == 0) {
            return true;
        }

        RedstoneMode mode = (RedstoneMode) this.manager.getSetting(Settings.REDSTONE_CONTROLLED);
        return mode == RedstoneMode.HIGH_SIGNAL ? this.getRedstoneState() : !this.getRedstoneState();
    }

    @Nonnull
    @Override
    public IConfigManager getConfigManager() {
        return this.manager;
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("upgrades".equals(name)) {
            return this.upgrades;
        }
        return "cells".equals(name) ? this.combinedInventory : null;
    }

    @Override
    public void updateSetting(IConfigManager manager, Settings settingName, Enum<?> newValue) {
        this.updateTask();
        this.saveChanges();
    }

    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.upgrades.getInstalledUpgrades(upgrade);
    }

    private boolean hasWork() {
        return this.isEnabled() && !ItemHandlerUtil.isEmpty(this.inputCells);
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.combinedInventory;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (inv == this.inputCells || inv == this.upgrades) {
            this.updateTask();
            this.saveChanges();
        }
    }

    @Nonnull
    @Override
    protected IItemHandler getItemHandlerForSide(@Nonnull Direction facing) {
        return facing != this.getUp() && facing != this.getUp().getOpposite() ? this.outputCellsExt : this.inputCellsExt;
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(TickRates.IOPort.getMin(), TickRates.IOPort.getMax(), !this.hasWork(), false);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (!this.getProxy().isActive()) {
            return TickRateModulation.IDLE;
        }

        TickRateModulation result = TickRateModulation.SLEEP;
        long itemsToMove = this.getTransferBudget();

        try {
            IEnergySource energy = this.getProxy().getEnergy();

            for (int slot = 0; slot < CELL_SLOTS; slot++) {
                ItemStack stack = this.inputCells.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }

                boolean shouldMove = true;

                for (IStorageChannel<? extends IAEStack<?>> channel : Api.instance().storage().storageChannels()) {
                    if (itemsToMove <= 0) {
                        break;
                    }

                    IMEMonitor<? extends IAEStack<?>> network =
                            (IMEMonitor<? extends IAEStack<?>>) this.getProxy().getStorage().getInventory(channel);
                    IMEInventory<?> inv = this.getInventory(stack, channel);
                    if (inv == null) {
                        continue;
                    }

                    if (this.manager.getSetting(Settings.OPERATION_MODE) == OperationMode.EMPTY) {
                        itemsToMove = this.transferContents(energy, inv, network, itemsToMove, channel);
                    } else {
                        itemsToMove = this.transferContents(energy, network, inv, itemsToMove, channel);
                    }

                    shouldMove &= this.shouldMove(inv);
                    result = itemsToMove > 0 ? TickRateModulation.IDLE : TickRateModulation.URGENT;
                }

                if (itemsToMove > 0 && shouldMove && this.moveSlot(slot)) {
                    result = TickRateModulation.URGENT;
                }
            }
        } catch (GridAccessException ignored) {
            result = TickRateModulation.IDLE;
        }

        return result;
    }

    /**
     * Base budget is 8x AE2's IO port. Every AE2 speed card doubles it, every
     * CrazyAE improved speed card doubles it and every stacks card multiplies
     * it by 64.
     */
    private long getTransferBudget() {
        long budget = 2048L;
        budget <<= Math.min(this.upgrades.getInstalledUpgrades(Upgrades.SPEED), 4);
        budget <<= Math.min(this.upgrades.getInstalledCustom(CrazyUpgradeType.IMPROVED_SPEED), 4);
        budget <<= 3 * Math.min(this.upgrades.getInstalledCustom(CrazyUpgradeType.ADVANCED_SPEED), 4);

        int stacks = Math.min(this.upgrades.getInstalledCustom(CrazyUpgradeType.STACKS), 4);
        for (int i = 0; i < stacks; i++) {
            budget *= 64L;
        }

        return Math.min(budget, Long.MAX_VALUE / 4096);
    }

    private IMEInventory<?> getInventory(ItemStack stack, IStorageChannel<?> channel) {
        if (this.currentCell != stack) {
            this.currentCell = stack;
            this.cachedInventories = new IdentityHashMap<>();

            for (IStorageChannel<? extends IAEStack<?>> candidate : Api.instance().storage().storageChannels()) {
                this.cachedInventories.put(candidate,
                        Api.instance().registries().cell().getCellInventory(stack, null, candidate));
            }
        }

        return this.cachedInventories == null ? null : this.cachedInventories.get(channel);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private long transferContents(IEnergySource energy, IMEInventory src, IMEInventory destination,
                                  long itemsToMove, IStorageChannel channel) {
        IItemList<? extends IAEStack> list;
        if (src instanceof IMEMonitor) {
            list = ((IMEMonitor) src).getStorageList();
        } else {
            list = src.getAvailableItems(src.getChannel().createList());
        }

        itemsToMove *= channel.transferFactor();

        boolean didStuff;
        do {
            didStuff = false;

            for (IAEStack stack : list) {
                long totalSize = stack.getStackSize();
                if (totalSize <= 0) {
                    continue;
                }

                IAEStack leftover = destination.injectItems(stack, Actionable.SIMULATE, this.mySrc);
                long possible = leftover == null ? totalSize : totalSize - leftover.getStackSize();
                if (possible <= 0) {
                    continue;
                }

                possible = Math.min(possible, itemsToMove);
                stack.setStackSize(possible);

                IAEStack extracted = src.extractItems(stack, Actionable.MODULATE, this.mySrc);
                if (extracted == null) {
                    continue;
                }

                possible = extracted.getStackSize();
                IAEStack failed = Platform.poweredInsert(energy, destination, extracted, this.mySrc);
                if (failed != null) {
                    possible -= failed.getStackSize();
                    src.injectItems(failed, Actionable.MODULATE, this.mySrc);
                }

                if (possible > 0) {
                    itemsToMove -= possible;
                    didStuff = true;
                }
                break;
            }
        } while (itemsToMove > 0 && didStuff);

        return itemsToMove / channel.transferFactor();
    }

    private boolean shouldMove(IMEInventory<?> inv) {
        FullnessMode mode = (FullnessMode) this.manager.getSetting(Settings.FULLNESS_MODE);
        return inv != null && this.matches(mode, inv);
    }

    private boolean moveSlot(int slot) {
        InventoryAdaptor adaptor = new AdaptorItemHandler(this.outputCells);
        if (adaptor.addItems(this.inputCells.getStackInSlot(slot)).isEmpty()) {
            this.inputCells.setStackInSlot(slot, ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    @SuppressWarnings("rawtypes")
    private boolean matches(FullnessMode mode, IMEInventory src) {
        if (mode == FullnessMode.HALF) {
            return true;
        }

        IItemList<? extends IAEStack> list;
        if (src instanceof IMEMonitor) {
            list = ((IMEMonitor) src).getStorageList();
        } else {
            list = src.getAvailableItems(src.getChannel().createList());
        }

        if (mode == FullnessMode.EMPTY) {
            return list.isEmpty();
        }

        IAEStack test = list.getFirstItem();
        if (test == null) {
            return false;
        }

        test.setStackSize(1);
        return src.injectItems(test, Actionable.SIMULATE, this.mySrc) != null;
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (int i = 0; i < this.upgrades.getSlots(); i++) {
            ItemStack stack = this.upgrades.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }

    @Override
    public TileEntity getTile() {
        return this;
    }
}
