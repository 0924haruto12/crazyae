package dev.beecube31.crazyae2.common.items.cells.portable;

import appeng.api.config.FuzzyMode;
import appeng.api.implementations.guiobjects.IGuiItem;
import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.api.storage.IStorageChannel;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.container.me.items.MEPortableCellContainer;
import appeng.core.AEConfig;
import appeng.core.Api;
import appeng.items.contents.CellConfig;
import appeng.items.contents.CellUpgrades;
import appeng.items.contents.PortableCellViewer;
import appeng.items.tools.powered.powersink.AEBasePoweredItem;
import dev.beecube31.crazyae2.common.interfaces.cells.ICrazyCellItem;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Long-capacity portable item cell.
 *
 * <p>AE2 8.4.7's {@code PortableCellItem} is hard-wired to the
 * {@code IStorageCell} 32-bit contract, so CrazyAE implements the powered item
 * directly on top of {@link AEBasePoweredItem} and reuses AE2's
 * {@link MEPortableCellContainer} / {@link PortableCellViewer}.</p>
 */
public class CrazyPortableCellItem extends AEBasePoweredItem
        implements ICrazyCellItem<IAEItemStack>, IGuiItem {

    private final long bytes;
    private final long bytesPerType;
    private final int totalTypes;

    public CrazyPortableCellItem(long totalBytes, int totalTypes, Properties properties) {
        super(AEConfig.instance().getPortableCellBattery(), properties.stacksTo(1));
        this.bytes = totalBytes / 2L;
        this.bytesPerType = totalBytes / 128L;
        this.totalTypes = totalTypes;
    }

    @Override
    public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ContainerOpener.openContainer(MEPortableCellContainer.TYPE, player,
                ContainerLocator.forHand(player, hand));
        return new ActionResult<>(ActionResultType.sidedSuccess(world.isClientSide()),
                player.getItemInHand(hand));
    }

    @Override
    public IGuiItemObject getGuiObject(ItemStack is, int playerInventorySlot, World world, @Nullable BlockPos pos) {
        return new PortableCellViewer(is, playerInventorySlot);
    }

    @Override
    public long getBytes(@Nonnull ItemStack cellItem) {
        return this.bytes;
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
    public boolean isBlackListed(@Nonnull ItemStack cellItem, @Nonnull IAEItemStack requestedAddition) {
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
        return 0.5D;
    }

    @Override
    public IStorageChannel<IAEItemStack> getChannel() {
        return Api.instance().storage().getStorageChannel(IItemStorageChannel.class);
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
        super.appendHoverText(stack, worldIn, tooltip, flagIn);
        Api.instance().client().addCellInformation(
                Api.instance().registries().cell().getCellInventory(stack, null, this.getChannel()), tooltip);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }
}
