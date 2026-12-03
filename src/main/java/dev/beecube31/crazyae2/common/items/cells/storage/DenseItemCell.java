package dev.beecube31.crazyae2.common.items.cells.storage;

import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.Api;
import dev.beecube31.crazyae2.common.items.cells.BaseCell;

import javax.annotation.Nonnull;

public class DenseItemCell extends BaseCell<IAEItemStack> {
    public DenseItemCell(Properties properties, int totalBytes, int bytesPerType, int totalTypes, double idleDrain) {
        super(properties, totalBytes, bytesPerType, totalTypes, idleDrain);
    }

    @Nonnull
    @Override
    public IItemStorageChannel getChannel() {
        return Api.instance().storage().getStorageChannel(IItemStorageChannel.class);
    }
}
