package dev.beecube31.crazyae2.common.interfaces.cells;

import appeng.api.storage.IStorageChannel;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.storage.data.IAEStack;
import net.minecraft.item.ItemStack;

/**
 * Storage cell contract with 64-bit capacity support.
 *
 * <p>This interface deliberately does <b>not</b> extend
 * {@link appeng.api.implementations.items.IStorageCell}. AE2's basic cell
 * handler claims any {@code IStorageCell} and its inventory is limited to
 * 32-bit byte counts; long cells are claimed by CrazyAE's own
 * {@code CrazyCellHandler} instead.</p>
 */
public interface ICrazyCellItem<T extends IAEStack<T>> extends ICellWorkbenchItem {

    long getBytes(ItemStack cellItem);

    long getBytesPerType(ItemStack cellItem);

    int getTotalTypes(ItemStack cellItem);

    boolean isBlackListed(ItemStack cellItem, T requestedAddition);

    boolean storableInStorageCell();

    boolean isStorageCell(ItemStack stack);

    double getIdleDrain();

    IStorageChannel<T> getChannel();
}
