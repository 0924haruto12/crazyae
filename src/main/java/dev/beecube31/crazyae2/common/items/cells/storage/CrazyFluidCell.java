package dev.beecube31.crazyae2.common.items.cells.storage;

import appeng.api.storage.channels.IFluidStorageChannel;
import appeng.api.storage.data.IAEFluidStack;
import appeng.core.Api;
import dev.beecube31.crazyae2.common.items.cells.CrazyCellItemBase;

import javax.annotation.Nonnull;

/**
 * Long-capacity fluid storage cell (8GB and above).
 */
public class CrazyFluidCell extends CrazyCellItemBase<IAEFluidStack> {

    public CrazyFluidCell(Properties properties, long totalBytes, long bytesPerType, int totalTypes,
                          double idleDrain) {
        super(properties, totalBytes, bytesPerType, totalTypes, idleDrain);
    }

    @Nonnull
    @Override
    public IFluidStorageChannel getChannel() {
        return Api.instance().storage().getStorageChannel(IFluidStorageChannel.class);
    }
}
