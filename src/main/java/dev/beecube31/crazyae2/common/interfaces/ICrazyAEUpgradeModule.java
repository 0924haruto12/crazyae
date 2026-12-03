package dev.beecube31.crazyae2.common.interfaces;

import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;

/**
 * Marker/behaviour interface for the upgrade cards CrazyAE adds.
 *
 * <p>Unlike AE2's {@code IUpgradeModule}, this interface exposes a CrazyAE
 * specific upgrade type so CrazyAE machines can accept both the standard AE2
 * cards and their own speed/stacks cards.</p>
 */
public interface ICrazyAEUpgradeModule {
    @Nonnull
    CrazyUpgradeType getCrazyUpgradeType(ItemStack stack);
}
