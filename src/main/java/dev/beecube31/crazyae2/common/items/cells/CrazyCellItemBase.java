package dev.beecube31.crazyae2.common.items.cells;

import appeng.api.config.FuzzyMode;
import appeng.api.storage.data.IAEStack;
import appeng.core.Api;
import appeng.items.AEBaseItem;
import appeng.items.contents.CellConfig;
import appeng.items.contents.CellUpgrades;
import dev.beecube31.crazyae2.common.interfaces.cells.ICrazyCellItem;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Shared implementation for the long-capacity storage cells. The only thing a
 * subclass has to provide is the storage channel.
 */
public abstract class CrazyCellItemBase<T extends IAEStack<T>> extends AEBaseItem implements ICrazyCellItem<T> {
    protected final long totalBytes;
    protected final long bytesPerType;
    protected final int totalTypes;
    protected final double idleDrain;

    public CrazyCellItemBase(Properties properties, long totalBytes, long bytesPerType, int totalTypes,
                             double idleDrain) {
        super(properties.stacksTo(1));
        this.totalBytes = totalBytes;
        this.bytesPerType = bytesPerType;
        this.totalTypes = totalTypes;
        this.idleDrain = idleDrain;
    }

    @Override
    public long getBytes(@Nonnull ItemStack cellItem) {
        return this.totalBytes;
    }

    @Override
    public long getBytesPerType(@Nonnull ItemStack cellItem) {
        return this.bytesPerType;
    }

    @Override
    public int getTotalTypes(@Nonnull ItemStack cellItem) {
        return this.totalTypes;
    }

    @Override
    public boolean isBlackListed(@Nonnull ItemStack cellItem, @Nonnull T requestedAddition) {
        return false;
    }

    @Override
    public boolean storableInStorageCell() {
        return false;
    }

    @Override
    public boolean isStorageCell(@Nonnull ItemStack stack) {
        return true;
    }

    @Override
    public double getIdleDrain() {
        return this.idleDrain;
    }

    @Override
    public boolean isEditable(ItemStack is) {
        return true;
    }

    @Override
    public IItemHandler getUpgradesInventory(ItemStack is) {
        return new CellUpgrades(is, 2);
    }

    @Override
    public IItemHandler getConfigInventory(ItemStack is) {
        return new CellConfig(is);
    }

    @Override
    public FuzzyMode getFuzzyMode(ItemStack is) {
        final CompoundNBT tag = is.getOrCreateTag();
        final String mode = tag.getString("FuzzyMode");
        if (mode.isEmpty()) {
            return FuzzyMode.IGNORE_ALL;
        }
        try {
            return FuzzyMode.valueOf(mode);
        } catch (Throwable ignored) {
            return FuzzyMode.IGNORE_ALL;
        }
    }

    @Override
    public void setFuzzyMode(ItemStack is, FuzzyMode fzMode) {
        is.getOrCreateTag().putString("FuzzyMode", fzMode.name());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(ItemStack stack, World worldIn, List<ITextComponent> tooltip, ITooltipFlag flagIn) {
        Api.instance().client().addCellInformation(
                Api.instance().registries().cell().getCellInventory(stack, null, this.getChannel()), tooltip);
    }
}
