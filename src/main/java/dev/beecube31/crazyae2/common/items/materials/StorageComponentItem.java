package dev.beecube31.crazyae2.common.items.materials;

import appeng.api.implementations.items.IStorageComponent;
import appeng.items.AEBaseItem;
import net.minecraft.item.ItemStack;

public class StorageComponentItem extends AEBaseItem implements IStorageComponent {
    private final long bytes;

    public StorageComponentItem(Properties properties, long bytes) {
        super(properties);
        this.bytes = bytes;
    }

    @Override
    public int getBytes(ItemStack is) {
        return (int) Math.min(Integer.MAX_VALUE, this.bytes);
    }

    /**
     * Exact 64-bit size. AE2's {@code IStorageComponent} only exposes an
     * {@code int}, so this is the value used by CrazyAE's long cells.
     */
    public long getBytesLong(ItemStack is) {
        return this.bytes;
    }

    @Override
    public boolean isStorageComponent(ItemStack is) {
        return true;
    }
}
