package dev.beecube31.crazyae2.common.util;

import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.container.implementations.PriorityContainer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Hand;

/**
 * Small helper that funnels CrazyAE container opening through AE2's
 * {@link ContainerOpener} + {@link ContainerLocator} machinery. This keeps
 * locator bookkeeping in one place and also exposes AE2's priority GUI for any
 * CrazyAE tile implementing {@code IPriorityHost}.
 */
public final class CrazyContainerOpener {
    private CrazyContainerOpener() {
    }

    public static boolean openTile(ContainerType<?> type, PlayerEntity player, TileEntity tile) {
        return ContainerOpener.openContainer(type, player, ContainerLocator.forTileEntity(tile));
    }

    public static boolean openHand(ContainerType<?> type, PlayerEntity player, Hand hand) {
        return ContainerOpener.openContainer(type, player, ContainerLocator.forHand(player, hand));
    }

    /**
     * Opens AE2's priority screen for any tile implementing {@code IPriorityHost}.
     */
    public static boolean openPriority(PlayerEntity player, TileEntity tile) {
        return ContainerOpener.openContainer(PriorityContainer.TYPE, player, ContainerLocator.forTileEntity(tile));
    }
}
