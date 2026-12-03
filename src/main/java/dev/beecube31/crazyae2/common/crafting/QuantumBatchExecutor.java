package dev.beecube31.crazyae2.common.crafting;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.crafting.ICraftingMedium;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.core.Api;
import appeng.crafting.MECraftingInventory;
import appeng.me.cache.CraftingGridCache;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import dev.beecube31.crazyae2.common.interfaces.crafting.IQuantumCraftingProvider;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import dev.beecube31.crazyae2.mixins.crafting.AccessorCraftingCPUCluster;
import dev.beecube31.crazyae2.mixins.crafting.AccessorTaskProgress;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Executes processing-pattern tasks of a crafting CPU in batches against
 * quantum crafting providers.
 *
 * <p>AE2 8.4.7's {@code CraftingCPUCluster.executeCrafting} pushes exactly one
 * craft per medium per call. A quantum CPU can accept thousands at once, but
 * the loop must stay bounded so a CPU with millions of co-processors cannot
 * freeze the server. The hard limits come from {@link CrazyAEConfig}.</p>
 */
public final class QuantumBatchExecutor {

    private static final Map<CraftingCPUCluster, TickBudget> BUDGETS = new WeakHashMap<>();

    private QuantumBatchExecutor() {
    }

    /**
     * @return true when this cluster contains at least one quantum CPU tile
     */
    public static boolean isQuantumCluster(CraftingCPUCluster cluster) {
        final Iterator<appeng.tile.crafting.CraftingTileEntity> tiles = cluster.getTiles();
        while (tiles.hasNext()) {
            if (tiles.next() instanceof TileQuantumCPU) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return true when this quantum cluster already consumed its per-tick
     *         operation budget
     */
    public static boolean isBudgetExhausted(CraftingCPUCluster cluster) {
        final AccessorCraftingCPUCluster access = (AccessorCraftingCPUCluster) (Object) cluster;
        final TickBudget budget = BUDGETS.get(cluster);
        if (budget == null) {
            return false;
        }
        final long now = access.crazyae$getWorld().getGameTime();
        return budget.tick == now && budget.used >= CrazyAEConfig.maxQuantumOpsPerTick;
    }

    private static TickBudget budgetFor(CraftingCPUCluster cluster, long gameTime) {
        TickBudget budget = BUDGETS.get(cluster);
        if (budget == null || budget.tick != gameTime) {
            budget = new TickBudget(gameTime);
            BUDGETS.put(cluster, budget);
        }
        return budget;
    }

    /**
     * @return the number of crafts that were accepted this call
     */
    public static int execute(CraftingCPUCluster cluster, IEnergyGrid energyGrid, CraftingGridCache craftingGrid) {
        if (!isQuantumCluster(cluster)) {
            return 0;
        }

        final AccessorCraftingCPUCluster access = (AccessorCraftingCPUCluster) (Object) cluster;
        final Map<ICraftingPatternDetails, Object> tasks = access.crazyae$getTasks();
        if (tasks.isEmpty()) {
            return 0;
        }

        final TickBudget tickBudget = budgetFor(cluster, access.crazyae$getWorld().getGameTime());
        final int remainingBudget = CrazyAEConfig.maxQuantumOpsPerTick - tickBudget.used;
        if (remainingBudget <= 0) {
            return 0;
        }

        int maxOps = remainingBudget;
        if (access.crazyae$getRemainingOperations() < maxOps) {
            maxOps = Math.max(0, access.crazyae$getRemainingOperations());
        }
        if (maxOps <= 0) {
            return 0;
        }

        final long maxBatch = Math.max(1L, CrazyAEConfig.maxQuantumBatchPerProvider);
        final MECraftingInventory inventory = access.crazyae$getInventory();
        IActionSource actionSource = access.crazyae$getMachineSrc();
        if (actionSource == null) {
            actionSource = cluster.getActionSource();
        }

        int used = 0;
        Set<IQuantumCraftingProvider> touched = null;

        final Iterator<Map.Entry<ICraftingPatternDetails, Object>> iterator = tasks.entrySet().iterator();
        taskLoop:
        while (iterator.hasNext() && used < maxOps) {
            final Map.Entry<ICraftingPatternDetails, Object> entry = iterator.next();
            final ICraftingPatternDetails details = entry.getKey();
            final AccessorTaskProgress progress = (AccessorTaskProgress) entry.getValue();

            if (progress.crazyae$getValue() <= 0L) {
                iterator.remove();
                continue;
            }

            // Crafting (shaped/shapeless) patterns are simulated by AE2 itself;
            // only processing patterns are safe to batch.
            if (details.isCraftable()) {
                continue;
            }

            for (final ICraftingMedium medium : craftingGrid.getMediums(details)) {
                if (!(medium instanceof IQuantumCraftingProvider)) {
                    continue;
                }

                final IQuantumCraftingProvider provider = (IQuantumCraftingProvider) medium;
                if (provider.isBusy()) {
                    continue;
                }

                final long left = progress.crazyae$getValue();
                if (left <= 0L) {
                    break;
                }

                final long want = Math.min(Math.min(left, (long) (maxOps - used)), maxBatch);
                final Batch batch = extractBatch(details, inventory, want, energyGrid, actionSource);
                if (batch == null || batch.crafts <= 0L) {
                    continue;
                }

                if (!provider.pushBatch(details, batch.crafts, batch.outputs, batch.containerItems)) {
                    reinject(inventory, batch.extracted, actionSource);
                    continue;
                }

                used += (int) batch.crafts;
                for (final IAEItemStack output : batch.outputs) {
                    access.crazyae$postChange(output.copy(), actionSource);
                    access.crazyae$getWaitingFor().add(output.copy());
                    access.crazyae$postCraftingStatusChange(output.copy());
                }

                progress.crazyae$setValue(left - batch.crafts);
                final int operations = access.crazyae$getRemainingOperations() - (int) batch.crafts;
                access.crazyae$setRemainingOperations(Math.max(0, operations));
                access.crazyae$setSomethingChanged(true);

                if (touched == null) {
                    touched = new HashSet<>();
                }
                touched.add(provider);

                if (progress.crazyae$getValue() <= 0L) {
                    iterator.remove();
                    continue taskLoop;
                }
            }
        }

        if (touched != null) {
            for (final IQuantumCraftingProvider provider : touched) {
                provider.flushOutputs();
            }
        }

        if (used > 0) {
            access.crazyae$markDirty();
        }

        tickBudget.used += used;
        return used;
    }

    @Nullable
    private static Batch extractBatch(ICraftingPatternDetails details, MECraftingInventory inventory,
                                      long want, IEnergyGrid energyGrid, IActionSource actionSource) {
        long crafts = Math.min(want, estimateMaxCrafts(details, inventory, want, actionSource));
        if (crafts <= 0L) {
            return null;
        }

        final List<IAEItemStack> inputs = details.getInputs();

        for (int attempt = 0; attempt < 2 && crafts > 0L; attempt++) {
            double powerNeeded = 0.0;
            for (final IAEItemStack input : inputs) {
                if (input != null) {
                    powerNeeded += (double) saturatedMul(input.getStackSize(), crafts);
                }
            }

            final double available = powerNeeded <= 0.0
                    ? 0.0
                    : energyGrid.extractAEPower(powerNeeded, Actionable.SIMULATE, PowerMultiplier.CONFIG);
            if (powerNeeded > 0.0 && available < powerNeeded - 0.01) {
                final long scaled = (long) Math.floor(crafts * (available / powerNeeded));
                if (scaled <= 0L) {
                    return null;
                }
                crafts = scaled;
                continue;
            }

            final List<IAEItemStack> extracted = new ArrayList<>();
            boolean complete = true;

            for (final IAEItemStack input : inputs) {
                if (input == null) {
                    continue;
                }

                final long amount = saturatedMul(input.getStackSize(), crafts);
                final IAEItemStack got = inventory.extractItems(input.copy().setStackSize(amount),
                        Actionable.MODULATE, actionSource);

                if (got == null || got.getStackSize() < amount) {
                    if (got != null && got.getStackSize() > 0L) {
                        extracted.add(got);
                    }
                    complete = false;
                    break;
                }
                extracted.add(got);
            }

            if (!complete) {
                reinject(inventory, extracted, actionSource);
                crafts /= 2L;
                continue;
            }

            double consumed = 0.0;
            for (final IAEItemStack stack : extracted) {
                consumed += (double) stack.getStackSize();
            }

            if (consumed > 0.0) {
                final double actuallyExtracted = energyGrid.extractAEPower(consumed, Actionable.MODULATE,
                        PowerMultiplier.CONFIG);
                if (actuallyExtracted < consumed - 0.01) {
                    reinject(inventory, extracted, actionSource);
                    final long scaled = (long) Math.floor(crafts * (actuallyExtracted / consumed));
                    if (scaled <= 0L) {
                        return null;
                    }
                    crafts = scaled;
                    continue;
                }
            }

            final IItemList<IAEItemStack> outputs = Api.instance().storage()
                    .<IAEItemStack, IItemStorageChannel>getStorageChannel(IItemStorageChannel.class)
                    .createList();
            for (final IAEItemStack output : details.getOutputs()) {
                outputs.add(output.copy().setStackSize(saturatedMul(output.getStackSize(), crafts)));
            }

            final IItemList<IAEItemStack> containerItems = Api.instance().storage()
                    .<IAEItemStack, IItemStorageChannel>getStorageChannel(IItemStorageChannel.class)
                    .createList();

            return new Batch(crafts, outputs, containerItems, extracted);
        }

        return null;
    }

    private static long estimateMaxCrafts(ICraftingPatternDetails details, MECraftingInventory inventory,
                                          long limit, IActionSource actionSource) {
        long max = limit;

        for (final IAEItemStack input : details.getInputs()) {
            if (input == null) {
                continue;
            }

            final long perCraft = input.getStackSize();
            if (perCraft <= 0L) {
                continue;
            }

            final long requested = saturatedMul(perCraft, limit);
            final IAEItemStack got = inventory.extractItems(input.copy().setStackSize(requested),
                    Actionable.SIMULATE, actionSource);
            final long available = got == null ? 0L : got.getStackSize();

            max = Math.min(max, available / perCraft);
            if (max <= 0L) {
                return 0L;
            }
        }

        return max;
    }

    private static void reinject(MECraftingInventory inventory, List<IAEItemStack> extracted,
                                 IActionSource actionSource) {
        for (final IAEItemStack stack : extracted) {
            if (stack != null && stack.getStackSize() > 0L) {
                inventory.injectItems(stack, Actionable.MODULATE, actionSource);
            }
        }
    }

    private static long saturatedMul(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 0L;
        }
        if (a > Long.MAX_VALUE / b) {
            return Long.MAX_VALUE;
        }
        return a * b;
    }

    private static final class TickBudget {
        private final long tick;
        private int used;

        private TickBudget(long tick) {
            this.tick = tick;
        }
    }

    private static final class Batch {
        private final long crafts;
        private final IItemList<IAEItemStack> outputs;
        private final IItemList<IAEItemStack> containerItems;
        private final List<IAEItemStack> extracted;

        private Batch(long crafts, IItemList<IAEItemStack> outputs, IItemList<IAEItemStack> containerItems,
                      List<IAEItemStack> extracted) {
            this.crafts = crafts;
            this.outputs = outputs;
            this.containerItems = containerItems;
            this.extracted = extracted;
        }
    }
}
