package dev.beecube31.crazyae2.common.items.cells.inv;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.IStorageChannel;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellInventory;
import appeng.api.storage.cells.ICellInventoryHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IItemList;
import appeng.core.AELog;
import appeng.core.Api;
import dev.beecube31.crazyae2.common.interfaces.cells.ICrazyCellItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.items.IItemHandler;

/**
 * 64-bit storage cell inventory.
 *
 * <p>{@code storedItemCount} and the NBT {@code ic} tag are {@code long}, so a
 * single cell can hold far more than {@link Integer#MAX_VALUE} items. The item
 * list is persisted in the same {@code #n} / {@code @n} layout AE2 uses, which
 * keeps debugging tools and existing world data readable.</p>
 */
public class CrazyCellInventory<T extends IAEStack<T>> implements ICellInventory<T> {
    private static final int MAX_ITEM_TYPES = 63;
    private static final String ITEM_COUNT_TAG = "ic";
    private static final String ITEM_TYPE_TAG = "it";
    private static final String ITEM_SLOT = "#";
    private static final String ITEM_SLOT_COUNT = "@";

    private final ItemStack stack;
    private final ICrazyCellItem<T> cellType;
    private final IStorageChannel<T> channel;
    private final ISaveProvider container;
    private final int itemsPerByte;
    private final int maxItemTypes;

    private IItemList<T> cellItems;
    private short storedItems;
    private long storedItemCount;
    private boolean isPersisted = true;

    public CrazyCellInventory(ICrazyCellItem<T> cellType, ItemStack stack, ISaveProvider container) {
        this.stack = stack;
        this.cellType = cellType;
        this.channel = cellType.getChannel();
        this.container = container;
        this.itemsPerByte = Math.max(1, this.channel.getUnitsPerByte());

        int types = cellType.getTotalTypes(stack);
        this.maxItemTypes = Math.max(1, Math.min(MAX_ITEM_TYPES, types));

        final CompoundNBT tag = this.getTag();
        this.storedItems = tag.getShort(ITEM_TYPE_TAG);
        this.storedItemCount = tag.getLong(ITEM_COUNT_TAG);
    }

    public static boolean isCell(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof ICrazyCellItem;
    }

    private CompoundNBT getTag() {
        return this.stack.getOrCreateTag();
    }

    private IItemList<T> getCellItems() {
        if (this.cellItems == null) {
            this.cellItems = this.channel.createList();
            this.loadCellItems();
        }
        return this.cellItems;
    }

    private void loadCellItems() {
        this.cellItems.resetStatus();

        final int types = (int) Math.min((long) MAX_ITEM_TYPES, this.getStoredItemTypes());
        boolean corrupted = false;

        for (int slot = 0; slot < types; slot++) {
            final CompoundNBT entry = this.getTag().getCompound(ITEM_SLOT + slot);
            if (entry.isEmpty()) {
                corrupted = true;
                continue;
            }

            final T loaded = this.channel.createFromNBT(entry);
            if (loaded == null) {
                AELog.warn("Removing unreadable storage cell entry " + entry + " from " + this.stack);
                corrupted = true;
                continue;
            }

            long amount = this.getTag().getLong(ITEM_SLOT_COUNT + slot);
            if (amount <= 0L) {
                amount = loaded.getStackSize();
            }

            if (amount > 0L) {
                loaded.setStackSize(amount);
                this.cellItems.add(loaded);
            } else {
                corrupted = true;
            }
        }

        if (corrupted) {
            this.saveChanges();
        }
    }

    @Override
    public void persist() {
        if (this.isPersisted) {
            return;
        }

        final CompoundNBT tag = this.getTag();
        final short oldStoredItems = this.storedItems;

        long itemCount = 0L;
        int slot = 0;

        for (final T entry : this.getCellItems()) {
            final CompoundNBT data = new CompoundNBT();
            entry.writeToNBT(data);
            tag.put(ITEM_SLOT + slot, data);
            tag.putLong(ITEM_SLOT_COUNT + slot, entry.getStackSize());
            itemCount += entry.getStackSize();
            slot++;
        }

        this.storedItems = (short) this.getCellItems().size();
        if (this.storedItems == 0) {
            tag.remove(ITEM_TYPE_TAG);
        } else {
            tag.putShort(ITEM_TYPE_TAG, this.storedItems);
        }

        this.storedItemCount = itemCount;
        if (itemCount == 0L) {
            tag.remove(ITEM_COUNT_TAG);
        } else {
            tag.putLong(ITEM_COUNT_TAG, itemCount);
        }

        while (slot < oldStoredItems) {
            tag.remove(ITEM_SLOT + slot);
            tag.remove(ITEM_SLOT_COUNT + slot);
            slot++;
        }

        this.isPersisted = true;
    }

    private void saveChanges() {
        this.storedItems = (short) this.getCellItems().size();
        this.storedItemCount = 0L;
        for (final T entry : this.getCellItems()) {
            this.storedItemCount += entry.getStackSize();
        }

        this.isPersisted = false;
        if (this.container != null) {
            this.container.saveChanges(this);
        } else {
            this.persist();
        }
    }

    @Override
    public IItemList<T> getAvailableItems(IItemList<T> out) {
        for (final T entry : this.getCellItems()) {
            out.add(entry);
        }
        return out;
    }

    @Override
    public T injectItems(T input, Actionable mode, IActionSource src) {
        if (input == null || input.getStackSize() <= 0L) {
            return input;
        }

        if (this.cellType.isBlackListed(this.stack, input)) {
            return input;
        }

        // Do not allow non-empty storage cells to be recursively stored.
        if (input instanceof IAEItemStack && this.channel == Api.instance().storage()
                .getStorageChannel(IItemStorageChannel.class)) {
            final ItemStack nestedStack = ((IAEItemStack) input).getDefinition();
            final ICellInventoryHandler<IAEItemStack> nested = Api.instance().registries().cell()
                    .getCellInventory(nestedStack, null, Api.instance().storage()
                            .getStorageChannel(IItemStorageChannel.class));
            if (nested != null && !nested.getAvailableItems(Api.instance().storage()
                    .<IAEItemStack, IItemStorageChannel>getStorageChannel(IItemStorageChannel.class)
                    .createList()).isEmpty()) {
                return input;
            }
        }

        final T current = this.getCellItems().findPrecise(input);
        long remaining = this.getRemainingItemCount();
        if (remaining <= 0L) {
            return input;
        }

        if (current != null) {
            final long can = Math.min(input.getStackSize(), remaining);
            if (mode == Actionable.MODULATE) {
                current.setStackSize(current.getStackSize() + can);
                this.saveChanges();
            }

            if (can >= input.getStackSize()) {
                return null;
            }

            final T rest = input.copy();
            rest.setStackSize(input.getStackSize() - can);
            return rest;
        }

        if (!this.canHoldNewItem()) {
            return input;
        }

        remaining -= (long) this.getBytesPerType() * (long) this.itemsPerByte;
        if (remaining <= 0L) {
            return input;
        }

        final long can = Math.min(input.getStackSize(), remaining);
        if (mode == Actionable.MODULATE) {
            final T added = input.copy();
            added.setStackSize(can);
            this.getCellItems().add(added);
            this.saveChanges();
        }

        if (can >= input.getStackSize()) {
            return null;
        }

        final T rest = input.copy();
        rest.setStackSize(input.getStackSize() - can);
        return rest;
    }

    @Override
    public T extractItems(T request, Actionable mode, IActionSource src) {
        if (request == null || request.getStackSize() <= 0L) {
            return null;
        }

        final T entry = this.getCellItems().findPrecise(request);
        if (entry == null || entry.getStackSize() <= 0L) {
            return null;
        }

        final long amount = Math.min(entry.getStackSize(), request.getStackSize());
        final T result = request.copy();
        result.setStackSize(amount);

        if (mode == Actionable.MODULATE) {
            entry.setStackSize(entry.getStackSize() - amount);
            this.saveChanges();
        }

        return result;
    }

    @Override
    public ItemStack getItemStack() {
        return this.stack;
    }

    @Override
    public double getIdleDrain() {
        return this.cellType.getIdleDrain();
    }

    @Override
    public FuzzyMode getFuzzyMode() {
        return this.cellType.getFuzzyMode(this.stack);
    }

    @Override
    public IItemHandler getConfigInventory() {
        return this.cellType.getConfigInventory(this.stack);
    }

    @Override
    public IItemHandler getUpgradesInventory() {
        return this.cellType.getUpgradesInventory(this.stack);
    }

    @Override
    public int getBytesPerType() {
        return (int) Math.min(Integer.MAX_VALUE, this.cellType.getBytesPerType(this.stack));
    }

    @Override
    public boolean canHoldNewItem() {
        final long bytesFree = this.getFreeBytes();
        final long perType = this.getBytesPerType();
        return (bytesFree > perType || bytesFree == perType && this.getUnusedItemCount() > 0)
                && this.getRemainingItemTypes() > 0L;
    }

    @Override
    public long getTotalBytes() {
        return this.cellType.getBytes(this.stack);
    }

    @Override
    public long getFreeBytes() {
        final long free = this.getTotalBytes() - this.getUsedBytes();
        return Math.max(0L, free);
    }

    @Override
    public long getUsedBytes() {
        final long bytesForItemCount = (this.getStoredItemCount() + (long) this.getUnusedItemCount())
                / (long) this.itemsPerByte;
        return this.getStoredItemTypes() * (long) this.getBytesPerType() + bytesForItemCount;
    }

    @Override
    public long getTotalItemTypes() {
        return this.maxItemTypes;
    }

    @Override
    public long getStoredItemCount() {
        return this.storedItemCount;
    }

    @Override
    public long getStoredItemTypes() {
        return this.storedItems;
    }

    @Override
    public long getRemainingItemTypes() {
        final long perType = this.getBytesPerType();
        final long basedOnStorage = perType <= 0L ? 0L : this.getFreeBytes() / perType;
        final long basedOnTotal = this.getTotalItemTypes() - this.getStoredItemTypes();
        return Math.min(basedOnStorage, basedOnTotal);
    }

    @Override
    public long getRemainingItemCount() {
        final long remaining = this.getFreeBytes() * (long) this.itemsPerByte + (long) this.getUnusedItemCount();
        return Math.max(0L, remaining);
    }

    @Override
    public int getUnusedItemCount() {
        final int remainder = (int) (this.getStoredItemCount() % (long) this.itemsPerByte);
        return remainder == 0 ? 0 : this.itemsPerByte - remainder;
    }

    @Override
    public CellState getStatusForCell() {
        if (this.getStoredItemTypes() == 0L) {
            return CellState.EMPTY;
        }
        if (this.canHoldNewItem()) {
            return CellState.NOT_EMPTY;
        }
        return this.getRemainingItemCount() > 0L ? CellState.TYPES_FULL : CellState.FULL;
    }

    @Override
    public IStorageChannel<T> getChannel() {
        return this.channel;
    }
}
