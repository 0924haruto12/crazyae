package dev.beecube31.crazyae2.common.items.cells.storage;

import appeng.api.storage.channels.IFluidStorageChannel;
import appeng.api.storage.data.IAEFluidStack;
import appeng.core.Api;
import dev.beecube31.crazyae2.common.items.cells.BaseCell;

import javax.annotation.Nonnull;

public class DenseFluidCell extends BaseCell<IAEFluidStack> {
    public DenseFluidCell(Properties properties, int totalBytes, int bytesPerType, int totalTypes, double idleDrain) {
        super(properties, totalBytes, bytesPerType, totalTypes, idleDrain);
    }

    @Nonnull
    @Override
    public IFluidStorageChannel getChannel() {
        return Api.instance().storage().getStorageChannel(IFluidStorageChannel.class);
    }
}
