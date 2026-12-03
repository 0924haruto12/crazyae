package dev.beecube31.crazyae2.common.items.cells.inv;

import appeng.api.storage.IStorageChannel;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ICellInventory;
import appeng.api.storage.cells.ICellInventoryHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.data.IAEStack;
import appeng.me.storage.BasicCellInventoryHandler;
import dev.beecube31.crazyae2.common.interfaces.cells.ICrazyCellItem;
import net.minecraft.item.ItemStack;

/**
 * Claims CrazyAE long cells. Registered <b>after</b> AE2's
 * {@code BasicCellHandler} so all existing 256K-2GB cells keep working through
 * the vanilla code path.
 */
public final class CrazyCellHandler implements ICellHandler {
    public static final CrazyCellHandler INSTANCE = new CrazyCellHandler();

    private CrazyCellHandler() {
    }

    @Override
    public boolean isCell(ItemStack is) {
        return CrazyCellInventory.isCell(is);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends IAEStack<T>> ICellInventoryHandler<T> getCellInventory(
            ItemStack is, ISaveProvider container, IStorageChannel<T> channel) {
        if (!CrazyCellInventory.isCell(is)) {
            return null;
        }

        final ICrazyCellItem<?> cell = (ICrazyCellItem<?>) is.getItem();
        if (cell.getChannel() != channel || !cell.isStorageCell(is)) {
            return null;
        }

        final ICellInventory<T> inventory = new CrazyCellInventory<>((ICrazyCellItem<T>) cell, is, container);
        return new BasicCellInventoryHandler<>(inventory, channel);
    }
}
