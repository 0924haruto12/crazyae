package dev.beecube31.crazyae2.common.tile.trashcans;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.Api;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.Platform;
import appeng.util.inv.filter.IAEItemFilter;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.Collection;

/**
 * Voids item stacks that match its ghost filter from the ME network.
 */
public class TileTrashcanItems extends TileTrashcanBase {
    private final AppEngInternalInventory config;

    public TileTrashcanItems() {
        super(TileEntities.TRASHCAN_ITEMS.get(), TrashcanType.ITEMS);
        this.config = new AppEngInternalInventory(this, CONFIG_SLOTS, 1, new ConfigFilter());
    }

    public IItemHandler getConfig() {
        return this.config;
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.config;
    }

    @Override
    public boolean hasWork() {
        for (int i = 0; i < this.config.getSlots(); i++) {
            if (!this.config.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected int getBaseOperationsPerTick() {
        return CrazyAEConfig.trashcanBaseOperations;
    }

    @Nonnull
    @Override
    protected TickRateModulation doVoidWork(int ticksSinceLastCall) {
        try {
            final IEnergyGrid energy = this.getProxy().getEnergy();
            final IItemStorageChannel channel = Api.instance().storage().getStorageChannel(IItemStorageChannel.class);
            final IMEMonitor<IAEItemStack> monitor = this.getProxy().getStorage().getInventory(channel);
            final long budgetPerFilter = (long) this.getOperationsPerTick() * Math.max(1, ticksSinceLastCall);
            final FuzzyMode fuzzyMode = (FuzzyMode) this.configManager.getSetting(Settings.FUZZY_MODE);
            boolean worked = false;

            for (int i = 0; i < this.config.getSlots(); i++) {
                final ItemStack filter = this.config.getStackInSlot(i);
                if (filter.isEmpty()) {
                    continue;
                }

                final IAEItemStack request = channel.createStack(filter);
                if (request == null) {
                    continue;
                }
                request.setStackSize(budgetPerFilter);

                if (this.getInstalledUpgrades(appeng.api.config.Upgrades.FUZZY) > 0) {
                    final Collection<IAEItemStack> fuzzy = monitor.getStorageList().findFuzzy(request, fuzzyMode);
                    for (IAEItemStack candidate : fuzzy) {
                        if (candidate.getStackSize() > 0 && Platform.poweredExtraction(energy, monitor,
                                candidate.copy().setStackSize(budgetPerFilter), this.actionSource, Actionable.MODULATE) != null) {
                            worked = true;
                        }
                    }
                } else {
                    final IAEItemStack precise = monitor.getStorageList().findPrecise(request);
                    if (precise != null && precise.getStackSize() > 0
                            && Platform.poweredExtraction(energy, monitor, precise.copy().setStackSize(budgetPerFilter),
                            this.actionSource, Actionable.MODULATE) != null) {
                        worked = true;
                    }
                }
            }

            return worked ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
        } catch (Exception ignored) {
            return TickRateModulation.SLOWER;
        }
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, appeng.util.inv.InvOperation mc, ItemStack removedStack,
                                  ItemStack newStack) {
        super.onChangeInventory(inv, slot, mc, removedStack, newStack);
        if (inv == this.config) {
            this.alertTickManager();
        }
    }

    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.upgrades.writeToNBT(data, "upgrades");
        return data;
    }

    @Override
    public void load(@Nonnull net.minecraft.block.BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.upgrades.readFromNBT(data, "upgrades");
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("config".equals(name)) {
            return this.config;
        }
        return super.getInventoryByName(name);
    }

    private static class ConfigFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return false;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return false;
        }
    }
}
