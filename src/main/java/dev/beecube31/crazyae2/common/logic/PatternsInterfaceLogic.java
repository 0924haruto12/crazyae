package dev.beecube31.crazyae2.common.logic;

import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.api.implementations.tiles.ICraftingMachine;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingProviderHelper;
import appeng.api.networking.events.MENetworkCraftingPatternChange;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.core.Api;
import appeng.me.GridAccessException;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.InventoryAdaptor;
import dev.beecube31.crazyae2.common.interfaces.PatternsInterfaceHost;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Pattern pushing logic shared by the patterns interface block and cable part.
 * Patterns are decoded once and offered to the crafting grid; pushed items are
 * inserted into adjacent inventories or crafting machines, with any remainder
 * kept in the nine slot return buffer for a later retry.
 */
public class PatternsInterfaceLogic implements IGridTickable, ICraftingProvider {
    public static final int PATTERN_SLOTS = 72;
    public static final int RETURN_SLOTS = 9;

    private final PatternsInterfaceHost host;
    private final AppEngInternalInventory patterns;
    private final AppEngInternalInventory returnInv;
    private final CrazyUpgradeInventory upgrades;
    private final ConfigManager configManager;
    private final List<ICraftingPatternDetails> craftingList = new ArrayList<>();
    private int priority;

    public PatternsInterfaceLogic(PatternsInterfaceHost host) {
        this.host = host;
        this.patterns = new AppEngInternalInventory(host, PATTERN_SLOTS, 1);
        this.returnInv = new AppEngInternalInventory(host, RETURN_SLOTS);
        this.upgrades = new CrazyUpgradeInventory(host, 0);
        this.configManager = new ConfigManager(host);
        this.configManager.registerSetting(Settings.BLOCK, YesNo.NO);
    }

    public AppEngInternalInventory getPatterns() {
        return this.patterns;
    }

    public AppEngInternalInventory getReturnInv() {
        return this.returnInv;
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

    public int getInstalledUpgrades(appeng.api.config.Upgrades upgrade) {
        return this.upgrades.getInstalledUpgrades(upgrade);
    }

    public boolean isActive() {
        return this.host.getProxy().isActive();
    }

    public void initialize() {
        this.updateCraftingList();
    }

    public void gridChanged() {
        this.updateCraftingList();
    }

    public void onChangeInventory() {
        this.updateCraftingList();
        this.host.saveChanges();
    }

    private World getWorld() {
        return this.host.getTileEntity().getLevel();
    }

    private boolean isBlocking() {
        return this.configManager.getSetting(Settings.BLOCK) == YesNo.YES;
    }

    public void updateCraftingList() {
        World world = this.getWorld();
        this.craftingList.clear();

        if (world == null || world.isClientSide()) {
            return;
        }

        for (int i = 0; i < this.patterns.getSlots(); i++) {
            ItemStack stack = this.patterns.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }

            ICraftingPatternDetails details = Api.instance().crafting().decodePattern(stack, world);
            if (details != null) {
                this.craftingList.add(details);
            }
        }

        this.postPatternChange();
    }

    private void postPatternChange() {
        try {
            this.host.getProxy().getGrid()
                    .postEvent(new MENetworkCraftingPatternChange(this.host, this.host.getProxy().getNode()));
        } catch (GridAccessException ignored) {
        }
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(5, 120, !this.hasWork(), true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (!this.isActive()) {
            return TickRateModulation.SLEEP;
        }

        this.retryReturns();
        return this.hasWork() ? TickRateModulation.URGENT : TickRateModulation.SLEEP;
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        if (!this.isActive()) {
            return;
        }

        for (ICraftingPatternDetails details : this.craftingList) {
            details.setPriority(this.priority);
            helper.addCraftingOption(this, details);
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, CraftingInventory table) {
        if (!this.isActive() || this.hasItemsToSend() || !this.craftingList.contains(details)) {
            return false;
        }

        TileEntity tile = this.host.getTileEntity();
        World world = this.getWorld();
        if (world == null) {
            return false;
        }

        for (Direction side : this.host.getTargets()) {
            TileEntity target = world.getBlockEntity(tile.getBlockPos().relative(side));
            if (target == null) {
                continue;
            }

            if (target instanceof PatternsInterfaceHost
                    && this.host.getProxy().isActive()
                    && this.sameGrid((PatternsInterfaceHost) target)) {
                // Do not bounce patterns between two interfaces on the same network.
                continue;
            }

            if (target instanceof ICraftingMachine) {
                ICraftingMachine machine = (ICraftingMachine) target;
                if (machine.acceptsPlans() && machine.pushPattern(details, table, side.getOpposite())) {
                    return true;
                }
                continue;
            }

            InventoryAdaptor adaptor = InventoryAdaptor.getAdaptor(target, side.getOpposite());
            if (adaptor == null) {
                continue;
            }
            if (this.isBlocking() && !adaptor.simulateRemove(1, ItemStack.EMPTY, null).isEmpty()) {
                continue;
            }
            if (!this.acceptsItems(adaptor, table)) {
                continue;
            }

            for (int slot = 0; slot < table.getContainerSize(); slot++) {
                ItemStack stack = table.getItem(slot);
                if (!stack.isEmpty()) {
                    this.storeReturn(adaptor.addItems(stack.copy()));
                }
            }

            this.retryReturns();
            return true;
        }

        return false;
    }

    @Override
    public boolean isBusy() {
        return this.hasItemsToSend();
    }

    private boolean sameGrid(PatternsInterfaceHost other) {
        try {
            return this.host.getProxy().getGrid() == other.getProxy().getGrid();
        } catch (GridAccessException ignored) {
            return false;
        }
    }

    private boolean acceptsItems(InventoryAdaptor adaptor, CraftingInventory table) {
        for (int slot = 0; slot < table.getContainerSize(); slot++) {
            ItemStack stack = table.getItem(slot);
            if (!stack.isEmpty() && !adaptor.simulateAdd(stack.copy()).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void storeReturn(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        for (int slot = 0; slot < this.returnInv.getSlots(); slot++) {
            if (this.returnInv.getStackInSlot(slot).isEmpty()) {
                this.returnInv.setStackInSlot(slot, stack);
                return;
            }
        }

        // No free buffer slot: retry immediately instead of voiding the items.
        this.pushToTargets(stack);
    }

    private boolean hasItemsToSend() {
        for (int slot = 0; slot < this.returnInv.getSlots(); slot++) {
            if (!this.returnInv.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private boolean hasWork() {
        return this.hasItemsToSend();
    }

    private void retryReturns() {
        for (int slot = 0; slot < this.returnInv.getSlots(); slot++) {
            ItemStack stack = this.returnInv.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            ItemStack leftover = this.pushToTargets(stack);
            this.returnInv.setStackInSlot(slot, leftover.isEmpty() ? ItemStack.EMPTY : leftover);
        }
    }

    private ItemStack pushToTargets(ItemStack stack) {
        TileEntity tile = this.host.getTileEntity();
        World world = this.getWorld();
        if (world == null || stack.isEmpty()) {
            return stack;
        }

        ItemStack remaining = stack;
        for (Direction side : this.host.getTargets()) {
            if (remaining.isEmpty()) {
                return ItemStack.EMPTY;
            }

            TileEntity target = world.getBlockEntity(tile.getBlockPos().relative(side));
            if (target == null) {
                continue;
            }
            if (target instanceof PatternsInterfaceHost && this.sameGrid((PatternsInterfaceHost) target)) {
                continue;
            }
            if (target instanceof ICraftingMachine) {
                continue;
            }

            InventoryAdaptor adaptor = InventoryAdaptor.getAdaptor(target, side.getOpposite());
            if (adaptor != null) {
                remaining = adaptor.addItems(remaining);
            }
        }

        return remaining;
    }

    public void save(CompoundNBT data, boolean includePatterns) {
        if (includePatterns) {
            this.patterns.writeToNBT(data, "patterns");
        }
        this.returnInv.writeToNBT(data, "returnInv");
        this.upgrades.writeToNBT(data, "upgrades");
        this.configManager.writeToNBT(data);
        data.putInt("priority", this.priority);
    }

    public void load(CompoundNBT data, boolean includePatterns) {
        if (includePatterns) {
            this.patterns.readFromNBT(data, "patterns");
        }
        this.returnInv.readFromNBT(data, "returnInv");
        this.upgrades.readFromNBT(data, "upgrades");
        this.configManager.readFromNBT(data);
        this.priority = data.getInt("priority");
    }
}
