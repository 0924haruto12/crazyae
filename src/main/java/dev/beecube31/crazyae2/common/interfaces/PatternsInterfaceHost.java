package dev.beecube31.crazyae2.common.interfaces;

import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.helpers.IPriorityHost;
import appeng.me.helpers.AENetworkProxy;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.IConfigManagerHost;
import appeng.util.inv.IAEAppEngInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

import java.util.EnumSet;

/**
 * Contract shared by the patterns interface block and cable part. Unlike AE2's
 * nine slot {@code DualityInterface} this host exposes 72 pattern slots plus a
 * nine slot return buffer, and pushes patterns into adjacent inventories or
 * crafting machines itself.
 */
public interface PatternsInterfaceHost extends IUpgradeableHost, IPriorityHost, IAEAppEngInventory,
        ICraftingProvider, IConfigManagerHost {
    AppEngInternalInventory getPatterns();

    AppEngInternalInventory getReturnInv();

    EnumSet<Direction> getTargets();

    TileEntity getTileEntity();

    AENetworkProxy getProxy();

    @Override
    void saveChanges();
}
