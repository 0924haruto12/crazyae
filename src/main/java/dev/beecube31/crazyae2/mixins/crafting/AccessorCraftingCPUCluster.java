package dev.beecube31.crazyae2.mixins.crafting;

import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.crafting.MECraftingInventory;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.me.helpers.MachineSource;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

/**
 * Field/method accessors for the 1.16.5 crafting CPU cluster. Used by the
 * quantum batch executor, which lives outside the mixin package.
 */
@Mixin(value = CraftingCPUCluster.class, remap = false)
public interface AccessorCraftingCPUCluster {

    @Accessor("tasks")
    Map<ICraftingPatternDetails, Object> crazyae$getTasks();

    @Accessor("inventory")
    MECraftingInventory crazyae$getInventory();

    @Accessor("waitingFor")
    IItemList<IAEItemStack> crazyae$getWaitingFor();

    @Accessor("machineSrc")
    MachineSource crazyae$getMachineSrc();

    @Accessor("remainingOperations")
    int crazyae$getRemainingOperations();

    @Accessor("remainingOperations")
    void crazyae$setRemainingOperations(int value);

    @Accessor("somethingChanged")
    boolean crazyae$isSomethingChanged();

    @Accessor("somethingChanged")
    void crazyae$setSomethingChanged(boolean value);

    @Invoker("postChange")
    void crazyae$postChange(IAEItemStack diff, appeng.api.networking.security.IActionSource src);

    @Invoker("postCraftingStatusChange")
    void crazyae$postCraftingStatusChange(IAEItemStack diff);

    @Invoker("markDirty")
    void crazyae$markDirty();

    @Invoker("getWorld")
    World crazyae$getWorld();
}
