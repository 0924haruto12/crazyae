package dev.beecube31.crazyae2.common.interfaces;

import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.crafting.ICraftingRequester;
import appeng.helpers.IPriorityHost;
import appeng.me.helpers.AENetworkProxy;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.IConfigManagerHost;
import appeng.util.inv.IAEAppEngInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

import java.util.EnumSet;

/**
 * Contract shared by the perfect interface block and cable part. It intentionally
 * does not extend AE2's {@code IInterfaceHost}: that interface requires a
 * {@code DualityInterface}, which is hard-coded to nine slots in AE2 8.4.7 and
 * cannot be reused for the 36 slot perfect interface.
 */
public interface PerfectInterfaceHost extends IUpgradeableHost, IPriorityHost, IAEAppEngInventory,
        ICraftingRequester, IConfigManagerHost {
    AppEngInternalAEInventory getConfig();

    AppEngInternalInventory getStorage();

    EnumSet<Direction> getTargets();

    TileEntity getTileEntity();

    AENetworkProxy getProxy();

    @Override
    void saveChanges();
}
