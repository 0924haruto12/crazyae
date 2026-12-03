package dev.beecube31.crazyae2.common.interfaces.crafting;

/**
 * Implemented by CrazyAE crafting units that can hold more than
 * {@link Integer#MAX_VALUE} bytes of crafting storage or that provide more
 * than one co-processor thread.
 *
 * <p>AE2's {@code CraftingTileEntity#getStorageBytes()} contract is an
 * {@code int}, so the saturated value is returned there and the exact
 * {@code long} value is only consumed by CrazyAE's crafting CPU mixin.</p>
 */
public interface ILongStorageProvider {
    long getStorageBytesLong();

    int getAcceleratorThreads();
}
