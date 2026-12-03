package dev.beecube31.crazyae2.common.items.cells.storage;

import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.core.Api;
import dev.beecube31.crazyae2.common.items.cells.CrazyCellItemBase;

import javax.annotation.Nonnull;

/**
 * Long-capacity item storage cell (8GB and above).
 */
public class CrazyItemCell extends CrazyCellItemBase<IAEItemStack> {

    public CrazyItemCell(Properties properties, long totalBytes, long bytesPerType, int totalTypes,
                         double idleDrain) {
        super(properties, totalBytes, bytesPerType, totalTypes, idleDrain);
    }

    @Nonnull
    @Override
    public IItemStorageChannel getChannel() {
        return Api.instance().storage().getStorageChannel(IItemStorageChannel.class);
    }
}
