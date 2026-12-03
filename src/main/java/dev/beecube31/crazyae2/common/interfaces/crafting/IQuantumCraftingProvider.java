package dev.beecube31.crazyae2.common.interfaces.crafting;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;

/**
 * Crafting provider that can accept a whole batch of identical crafts at once.
 *
 * <p>AE2 8.4.7 only exposes the single-craft
 * {@link ICraftingProvider#pushPattern(ICraftingPatternDetails, net.minecraft.inventory.CraftingInventory)}
 * contract. The quantum CPU implements this extended interface so the crafting
 * CPU batch hook in {@code MixinCraftingCPUCluster} can hand it thousands of
 * crafts per tick without building one {@code CraftingInventory} per craft.</p>
 */
public interface IQuantumCraftingProvider extends ICraftingProvider {

    /**
     * Accepts {@code crafts} executions of a processing pattern.
     *
     * @param details        decoded pattern being executed
     * @param crafts         number of executions to schedule
     * @param outputs        items produced by the batch (already multiplied)
     * @param containerItems container items returned by the batch
     * @return {@code true} when the batch was accepted
     */
    boolean pushBatch(ICraftingPatternDetails details, long crafts,
                      IItemList<IAEItemStack> outputs,
                      IItemList<IAEItemStack> containerItems);

    /**
     * Tries to move buffered outputs into the ME storage network.
     */
    void flushOutputs();
}
