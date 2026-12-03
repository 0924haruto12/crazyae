package dev.beecube31.crazyae2.common.items.tools;

import appeng.api.implementations.guiobjects.IGuiItem;
import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.items.AEBaseItem;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Opens the CrazyAE colorizer GUI. The GUI edits the client-side colorizer
 * config used to tint CrazyAE screens.
 */
public class ToolColorizer extends AEBaseItem implements IGuiItem {
    public ToolColorizer(Properties properties) {
        super(properties);
    }

    @Nonnull
    @Override
    public ActionResult<ItemStack> use(@Nonnull World world, @Nonnull PlayerEntity player, @Nonnull Hand hand) {
        if (!world.isClientSide() && player instanceof net.minecraft.entity.player.ServerPlayerEntity) {
            CrazyContainerOpener.openHand(Containers.COLORIZER.get(), player, hand);
        }
        return ActionResult.sidedSuccess(player.getItemInHand(hand), world.isClientSide());
    }

    @Override
    public IGuiItemObject getGuiObject(ItemStack stack, int inventorySlot, World world, @Nullable BlockPos pos) {
        return new ColorizerObj(stack);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nullable World world, @Nonnull List<ITextComponent> tooltip,
                                @Nonnull ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent("item.crazyae.colorizer.desc").withStyle(TextFormatting.GRAY));
    }
}
