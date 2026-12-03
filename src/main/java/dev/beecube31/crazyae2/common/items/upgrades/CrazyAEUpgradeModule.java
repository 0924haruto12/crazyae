package dev.beecube31.crazyae2.common.items.upgrades;

import appeng.items.AEBaseItem;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.interfaces.ICrazyAEUpgradeModule;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * A single item class for all CrazyAE upgrade cards. The card type is passed
 * through the item properties instead of creating a class per card.
 */
public class CrazyAEUpgradeModule extends AEBaseItem implements ICrazyAEUpgradeModule {
    private final CrazyUpgradeType type;

    public CrazyAEUpgradeModule(Properties properties, CrazyUpgradeType type) {
        super(properties);
        this.type = type;
    }

    @Nonnull
    @Override
    public CrazyUpgradeType getCrazyUpgradeType(ItemStack stack) {
        return this.type;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nullable World world, @Nonnull List<ITextComponent> tooltip,
                                @Nonnull ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new StringTextComponent(this.type.getDescription().getString())
                .withStyle(TextFormatting.GRAY));
    }
}
