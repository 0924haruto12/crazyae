package dev.beecube31.crazyae2.common.util.inv;

import appeng.api.config.Upgrades;
import appeng.api.implementations.items.IUpgradeModule;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.inv.IAEAppEngInventory;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.interfaces.ICrazyAEUpgradeModule;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.EnumMap;
import java.util.Map;

/**
 * Upgrade inventory that accepts both AE2 upgrade cards and CrazyAE upgrade
 * cards. The AE2 cards are counted through {@link Upgrades}, the CrazyAE cards
 * are counted through their {@link CrazyUpgradeType}.
 */
public class CrazyUpgradeInventory extends AppEngInternalInventory implements IAEAppEngInventory {
    private final IAEAppEngInventory parent;
    private final Map<CrazyUpgradeType, Integer> customCounts = new EnumMap<>(CrazyUpgradeType.class);
    private final Map<Upgrades, Integer> maxOverrides = new EnumMap<>(Upgrades.class);
    private final int[] counts = new int[Upgrades.values().length];
    private boolean cacheValid;

    public CrazyUpgradeInventory(IAEAppEngInventory parent, int slots) {
        super(null, slots, 1);
        this.parent = parent;
        this.setTileEntity(this);
        this.setFilter(new UpgradeFilter());
        for (int i = 0; i < slots; i++) {
            this.setMaxStackSize(i, 1);
        }
    }

    /**
     * Overrides the default maximum amount of an AE2 upgrade this inventory
     * accepts. CrazyAE machines call this to expose cards the shared defaults do
     * not enable (for example {@link Upgrades#CRAFTING} on the perfect
     * interface) or to raise the capacity limit.
     */
    public CrazyUpgradeInventory withMaxInstalled(Upgrades upgrade, int max) {
        this.maxOverrides.put(upgrade, max);
        this.cacheValid = false;
        return this;
    }

    public int getMaxInstalled(CrazyUpgradeType type) {
        return type.getMaxInstalled();
    }

    public int getMaxInstalled(Upgrades upgrade) {
        Integer override = this.maxOverrides.get(upgrade);
        if (override != null) {
            return override;
        }

        switch (upgrade) {
            case SPEED:
                return 4;
            case CAPACITY:
                return 4;
            case REDSTONE:
                return 2;
            case FUZZY:
            case INVERTER:
                return 1;
            case CRAFTING:
            default:
                return 0;
        }
    }

    public int getInstalledCustom(CrazyUpgradeType type) {
        this.updateCache();
        Integer value = this.customCounts.get(type);
        return value == null ? 0 : value;
    }

    public int getInstalledUpgrades(Upgrades upgrade) {
        this.updateCache();
        return this.counts[upgrade.ordinal()];
    }

    private void updateCache() {
        if (this.cacheValid) {
            return;
        }

        this.cacheValid = true;
        this.customCounts.clear();
        for (int i = 0; i < this.counts.length; i++) {
            this.counts[i] = 0;
        }

        for (int i = 0; i < this.getSlots(); i++) {
            ItemStack stack = this.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.getItem() instanceof ICrazyAEUpgradeModule) {
                CrazyUpgradeType type = ((ICrazyAEUpgradeModule) stack.getItem()).getCrazyUpgradeType(stack);
                if (type != null) {
                    Integer old = this.customCounts.get(type);
                    this.customCounts.put(type, old == null ? 1 : old + 1);
                }
                continue;
            }

            if (stack.getItem() instanceof IUpgradeModule) {
                Upgrades upgrade = ((IUpgradeModule) stack.getItem()).getType(stack);
                if (upgrade != null) {
                    this.counts[upgrade.ordinal()]++;
                }
            }
        }

        for (Map.Entry<CrazyUpgradeType, Integer> entry : this.customCounts.entrySet()) {
            entry.setValue(Math.min(entry.getValue(), this.getMaxInstalled(entry.getKey())));
        }

        for (Upgrades upgrade : Upgrades.values()) {
            this.counts[upgrade.ordinal()] = Math.min(this.counts[upgrade.ordinal()], this.getMaxInstalled(upgrade));
        }
    }

    private boolean canAccept(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        if (stack.getItem() instanceof ICrazyAEUpgradeModule) {
            CrazyUpgradeType type = ((ICrazyAEUpgradeModule) stack.getItem()).getCrazyUpgradeType(stack);
            return type != null && this.getInstalledCustom(type) < this.getMaxInstalled(type);
        }

        if (stack.getItem() instanceof IUpgradeModule) {
            Upgrades upgrade = ((IUpgradeModule) stack.getItem()).getType(stack);
            return upgrade != null && this.getInstalledUpgrades(upgrade) < this.getMaxInstalled(upgrade);
        }

        return false;
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.cacheValid = false;
        super.onContentsChanged(slot);
    }

    @Override
    public void saveChanges() {
        if (this.parent != null) {
            this.parent.saveChanges();
        }
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removedStack,
                                  ItemStack newStack) {
        this.cacheValid = false;
        if (this.parent != null) {
            this.parent.onChangeInventory(inv, slot, mc, removedStack, newStack);
        }
    }

    @Override
    public boolean isRemote() {
        return this.parent == null || this.parent.isRemote();
    }

    @Override
    protected boolean eventsEnabled() {
        return true;
    }

    private class UpgradeFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, @Nonnull ItemStack stack) {
            return CrazyUpgradeInventory.this.canAccept(stack);
        }
    }
}
