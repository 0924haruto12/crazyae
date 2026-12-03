package dev.beecube31.crazyae2.common.logic;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingGrid;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.Api;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.InventoryAdaptor;
import appeng.util.Platform;
import appeng.util.inv.AdaptorItemHandler;
import appeng.util.item.AEItemStack;
import dev.beecube31.crazyae2.common.interfaces.PerfectInterfaceHost;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.world.World;
import net.minecraftforge.items.wrapper.RangedWrapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

/**
 * Inventory keeping logic shared by the perfect interface block and cable part.
 *
 * <p>It keeps the configured amount of each of the 36 items in its storage and
 * exports surplus (or unconfigured) stock to adjacent inventories, falling back
 * to the ME network. Crafting cards request missing items through the network's
 * crafting grid.</p>
 */
public class PerfectInterfaceLogic implements IGridTickable {
    public static final int SLOTS = 36;

    private final PerfectInterfaceHost host;
    private final AppEngInternalAEInventory config;
    private final AppEngInternalInventory storage;
    private final CrazyUpgradeInventory upgrades;
    private final ConfigManager configManager;
    private final IActionSource actionSource;
    private final List<ItemStack> waitingToSend = new ArrayList<>();
    private final MultiCraftingBridge crafting;
    private int priority;

    public PerfectInterfaceLogic(PerfectInterfaceHost host) {
        this.host = host;
        this.config = new AppEngInternalAEInventory(host, SLOTS);
        this.storage = new AppEngInternalInventory(host, SLOTS);
        this.upgrades = new CrazyUpgradeInventory(host, 1)
                .withMaxInstalled(Upgrades.FUZZY, 1)
                .withMaxInstalled(Upgrades.CRAFTING, 1);
        this.configManager = new ConfigManager(host);
        this.configManager.registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        this.actionSource = new MachineSource(host);
        this.crafting = new MultiCraftingBridge(host);
    }

    public AppEngInternalAEInventory getConfig() {
        return this.config;
    }

    public AppEngInternalInventory getStorage() {
        return this.storage;
    }

    public CrazyUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public int getPriority() {
        return this.priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.upgrades.getInstalledUpgrades(upgrade);
    }

    public boolean isActive() {
        return this.host.getProxy().isActive();
    }

    public void initialize() {
        this.updateSleepiness();
    }

    public void gridChanged() {
        this.updateSleepiness();
    }

    public void onChangeInventory() {
        this.updateSleepiness();
        this.host.saveChanges();
    }

    private void updateSleepiness() {
        try {
            if (this.hasWork()) {
                this.host.getProxy().getTick().alertDevice(this.host.getProxy().getNode());
            } else {
                this.host.getProxy().getTick().sleepDevice(this.host.getProxy().getNode());
            }
        } catch (GridAccessException ignored) {
        }
    }

    private World getWorld() {
        return this.host.getTileEntity().getLevel();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 120, !this.hasWork(), true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        return this.tick(ticksSinceLastCall);
    }

    public TickRateModulation tick(int ticksSinceLastCall) {
        if (!this.isActive()) {
            return TickRateModulation.SLEEP;
        }

        if (!this.waitingToSend.isEmpty()) {
            this.pushItemsOut();
        }

        boolean didWork = false;
        World world = this.getWorld();
        if (world == null) {
            return TickRateModulation.SLEEP;
        }

        IMEMonitor<IAEItemStack> monitor = this.getItemMonitor();
        IEnergySource energy = this.getEnergySource();
        if (monitor == null || energy == null) {
            return TickRateModulation.SLEEP;
        }

        for (int slot = 0; slot < SLOTS; slot++) {
            didWork |= this.updateSlot(slot, world, monitor, energy);
        }

        if (!this.waitingToSend.isEmpty()) {
            this.pushItemsOut();
        }

        if (!this.hasWork()) {
            return TickRateModulation.SLEEP;
        }
        return didWork ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
    }

    private boolean updateSlot(int slot, World world, IMEMonitor<IAEItemStack> monitor, IEnergySource energy) {
        IAEItemStack cfg = this.config.getAEStackInSlot(slot);
        ItemStack stored = this.storage.getStackInSlot(slot);

        if (cfg == null || cfg.getStackSize() <= 0) {
            if (cfg != null) {
                this.config.setStackInSlot(slot, ItemStack.EMPTY);
            }
            if (!stored.isEmpty()) {
                this.offerToTargets(this.storage.extractItem(slot, stored.getCount(), false));
                return true;
            }
            return false;
        }

        long want = cfg.getStackSize();

        if (!stored.isEmpty() && !cfg.isSameType(stored)) {
            // Stock of a previously configured item: export it before refilling.
            this.offerToTargets(this.storage.extractItem(slot, stored.getCount(), false));
            return true;
        }

        long have = stored.isEmpty() ? 0 : stored.getCount();
        if (have < want) {
            IAEItemStack request = cfg.copy();
            request.setStackSize(want - have);
            IAEItemStack acquired = this.extractFromNetwork(monitor, energy, request);
            if (acquired != null) {
                ItemStack leftover = this.storage.insertItem(slot, acquired.createItemStack(), false);
                if (!leftover.isEmpty()) {
                    Platform.poweredInsert(energy, monitor, AEItemStack.fromItemStack(leftover), this.actionSource);
                }
                return true;
            }

            if (this.upgrades.getInstalledUpgrades(Upgrades.CRAFTING) > 0) {
                return this.requestCrafting(slot, want - have, request, world);
            }
            return false;
        }

        if (have > want) {
            this.offerToTargets(this.storage.extractItem(slot, (int) Math.min(have - want, Integer.MAX_VALUE), false));
            return true;
        }

        return false;
    }

    private IAEItemStack extractFromNetwork(IMEMonitor<IAEItemStack> monitor, IEnergySource energy, IAEItemStack request) {
        if (this.upgrades.getInstalledUpgrades(Upgrades.FUZZY) > 0) {
            FuzzyMode fuzzy = (FuzzyMode) this.configManager.getSetting(Settings.FUZZY_MODE);
            Collection<IAEItemStack> candidates = monitor.getStorageList().findFuzzy(request, fuzzy);
            for (IAEItemStack candidate : candidates) {
                IAEItemStack got = Platform.poweredExtraction(energy, monitor,
                        candidate.copy().setStackSize(request.getStackSize()), this.actionSource);
                if (got != null) {
                    return got;
                }
            }
            return null;
        }

        return Platform.poweredExtraction(energy, monitor, request, this.actionSource);
    }

    private boolean requestCrafting(int slot, long amount, IAEItemStack what, World world) {
        try {
            IGrid grid = this.host.getProxy().getGrid();
            ICraftingGrid craftingGrid = this.host.getProxy().getCrafting();
            InventoryAdaptor adaptor = new AdaptorItemHandler(new RangedWrapper(this.storage, slot, slot + 1));
            return this.crafting.handle(slot, amount, what, adaptor, world, grid, craftingGrid, this.actionSource);
        } catch (GridAccessException ignored) {
            return false;
        }
    }

    private void offerToTargets(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        this.waitingToSend.add(stack);
        this.pushItemsOut();
    }

    private void pushItemsOut() {
        if (this.waitingToSend.isEmpty()) {
            return;
        }

        TileEntity tile = this.host.getTileEntity();
        World world = tile.getLevel();
        if (world == null) {
            return;
        }

        java.util.ListIterator<ItemStack> iterator = this.waitingToSend.listIterator();
        while (iterator.hasNext()) {
            ItemStack whatToSend = iterator.next();

            for (Direction side : this.host.getTargets()) {
                TileEntity target = world.getBlockEntity(tile.getBlockPos().relative(side));
                if (target == null) {
                    continue;
                }

                InventoryAdaptor adaptor = InventoryAdaptor.getAdaptor(target, side.getOpposite());
                if (adaptor == null) {
                    continue;
                }

                ItemStack leftover = adaptor.addItems(whatToSend);
                if (leftover.isEmpty()) {
                    whatToSend = ItemStack.EMPTY;
                    break;
                }
                whatToSend = leftover;
            }

            if (whatToSend.isEmpty()) {
                iterator.remove();
            } else {
                iterator.set(whatToSend);
            }
        }
    }

    private boolean hasWork() {
        if (!this.waitingToSend.isEmpty()) {
            return true;
        }

        for (int slot = 0; slot < SLOTS; slot++) {
            IAEItemStack cfg = this.config.getAEStackInSlot(slot);
            ItemStack stored = this.storage.getStackInSlot(slot);

            if (cfg == null || cfg.getStackSize() <= 0) {
                if (!stored.isEmpty()) {
                    return true;
                }
                continue;
            }

            if (stored.isEmpty() || !cfg.isSameType(stored) || stored.getCount() != cfg.getStackSize()) {
                return true;
            }
        }

        return false;
    }

    private IMEMonitor<IAEItemStack> getItemMonitor() {
        try {
            return this.host.getProxy().getStorage()
                    .getInventory(Api.instance().storage().getStorageChannel(IItemStorageChannel.class));
        } catch (GridAccessException ignored) {
            return null;
        }
    }

    private IEnergySource getEnergySource() {
        try {
            return this.host.getProxy().getEnergy();
        } catch (GridAccessException ignored) {
            return null;
        }
    }

    public IAEItemStack injectCraftedItems(ICraftingLink link, IAEItemStack items, Actionable mode) {
        IMEMonitor<IAEItemStack> monitor = this.getItemMonitor();
        IEnergySource energy = this.getEnergySource();
        if (monitor == null || energy == null) {
            return items;
        }

        IAEItemStack simulated = Platform.poweredInsert(energy, monitor, items.copy(), this.actionSource, Actionable.SIMULATE);
        long accepted = items.getStackSize() - (simulated == null ? 0 : simulated.getStackSize());
        if (accepted <= 0) {
            return items;
        }

        IAEItemStack toInsert = items.copy();
        toInsert.setStackSize(accepted);
        if (mode == Actionable.MODULATE) {
            Platform.poweredInsert(energy, monitor, toInsert, this.actionSource, Actionable.MODULATE);
        }

        IAEItemStack remaining = items.copy();
        remaining.setStackSize(items.getStackSize() - accepted);
        return remaining.getStackSize() <= 0 ? null : remaining;
    }

    public void jobStateChange(ICraftingLink link) {
        this.crafting.jobStateChange(link);
    }

    public com.google.common.collect.ImmutableSet<ICraftingLink> getRequestedJobs() {
        return this.crafting.getRequestedJobs();
    }

    public void cancelCrafting() {
        this.crafting.cancel();
    }

    /**
     * Adds the inventories that are not part of the host's internal inventory to
     * a drop list. The configuration slots hold ghost items and are intentionally
     * not dropped.
     */
    public void addDrops(List<ItemStack> drops) {
        for (ItemStack stack : this.waitingToSend) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }

    public void save(CompoundNBT data, boolean includeStorage) {
        this.config.writeToNBT(data, "config");
        if (includeStorage) {
            this.storage.writeToNBT(data, "storage");
        }
        this.upgrades.writeToNBT(data, "upgrades");
        this.crafting.writeToNBT(data);
        data.putInt("priority", this.priority);

        ListNBT sendList = new ListNBT();
        for (ItemStack stack : this.waitingToSend) {
            if (!stack.isEmpty()) {
                CompoundNBT entry = new CompoundNBT();
                stack.save(entry);
                sendList.add(entry);
            }
        }
        data.put("waitingToSend", sendList);
    }

    public void load(CompoundNBT data, boolean includeStorage) {
        this.config.readFromNBT(data, "config");
        if (includeStorage) {
            this.storage.readFromNBT(data, "storage");
        }
        this.upgrades.readFromNBT(data, "upgrades");
        this.crafting.readFromNBT(data);
        this.priority = data.getInt("priority");

        this.waitingToSend.clear();
        ListNBT sendList = data.getList("waitingToSend", 10);
        for (int i = 0; i < sendList.size(); i++) {
            ItemStack stack = ItemStack.of(sendList.getCompound(i));
            if (!stack.isEmpty()) {
                this.waitingToSend.add(stack);
            }
        }
    }

    /**
     * Small adapter that hides AE2's package-private crafting tracker helpers.
     */
    private static final class MultiCraftingBridge {
        private final appeng.helpers.MultiCraftingTracker tracker;

        private MultiCraftingBridge(PerfectInterfaceHost host) {
            this.tracker = new appeng.helpers.MultiCraftingTracker(host, SLOTS);
        }

        private boolean handle(int slot, long amount, IAEItemStack what, InventoryAdaptor adaptor, World world,
                               IGrid grid, ICraftingGrid craftingGrid, IActionSource src) {
            return this.tracker.handleCrafting(slot, amount, what, adaptor, world, grid, craftingGrid, src);
        }

        private com.google.common.collect.ImmutableSet<ICraftingLink> getRequestedJobs() {
            return this.tracker.getRequestedJobs();
        }

        private void jobStateChange(ICraftingLink link) {
            this.tracker.jobStateChange(link);
        }

        private void cancel() {
            for (ICraftingLink link : this.tracker.getRequestedJobs()) {
                link.cancel();
            }
        }

        private void writeToNBT(CompoundNBT data) {
            this.tracker.writeToNBT(data);
        }

        private void readFromNBT(CompoundNBT data) {
            this.tracker.readFromNBT(data);
        }
    }
}
