package dev.beecube31.crazyae2.common.tile.crafting;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProviderHelper;
import appeng.api.networking.events.MENetworkCraftingPatternChange;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.storage.IMEInventory;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.storage.data.IItemList;
import appeng.core.Api;
import appeng.me.helpers.MachineSource;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.inv.InvOperation;
import appeng.util.inv.filter.IAEItemFilter;
import appeng.util.item.AEItemStack;
import dev.beecube31.crazyae2.common.interfaces.crafting.IQuantumCraftingProvider;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.common.tile.networking.TileCraftingUnitsCombiner;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Standalone quantum crafting CPU.
 *
 * <p>It is a crafting units combiner with an extra 1024-slot pattern inventory
 * and exposes itself as an {@link appeng.api.networking.crafting.ICraftingProvider}.
 * Outputs are buffered in {@link #pendingOutputs} and pushed into the ME
 * storage grid on every tick, so a busy network never loses crafted items.</p>
 */
public class TileQuantumCPU extends TileCraftingUnitsCombiner implements IQuantumCraftingProvider {
    public static final int UNIT_SLOTS = 18;
    public static final int PATTERN_SLOTS = 1024;
    public static final double IDLE_POWER = 4096.0;

    private static final String NBT_PATTERNS = "patterns";
    private static final String NBT_PENDING = "pendingOutputs";

    private final AppEngInternalInventory patternsInv =
            new AppEngInternalInventory(this, PATTERN_SLOTS, 1, new PatternFilter());
    private final IItemList<IAEItemStack> pendingOutputs = Api.instance().storage()
            .<IAEItemStack, IItemStorageChannel>getStorageChannel(IItemStorageChannel.class)
            .createList();
    private final IActionSource actionSource = new MachineSource(this);

    private List<ICraftingPatternDetails> patterns = Collections.emptyList();
    private boolean patternsDirty = true;
    private boolean outputBlocked = false;

    public TileQuantumCPU() {
        super(TileEntities.QUANTUM_CPU.get(), UNIT_SLOTS, IDLE_POWER);
    }

    public AppEngInternalInventory getPatternsInv() {
        return this.patternsInv;
    }

    public static boolean isSupportedPattern(ItemStack stack, World world) {
        if (stack.isEmpty()) {
            return false;
        }
        return Api.instance().crafting().decodePattern(stack, world) != null;
    }

    /**
     * Attempts to insert a single encoded pattern into a free slot.
     *
     * @return the remainder that did not fit
     */
    public ItemStack acceptPattern(ItemStack pattern) {
        if (!isSupportedPattern(pattern, this.getLevel())) {
            return pattern;
        }

        final ItemStack copy = pattern.copy();
        for (int i = 0; i < this.patternsInv.getSlots(); i++) {
            if (this.patternsInv.getStackInSlot(i).isEmpty()) {
                this.patternsInv.setStackInSlot(i, copy);
                return ItemStack.EMPTY;
            }
        }
        return pattern;
    }

    public boolean hasFreePatternSlot() {
        for (int i = 0; i < this.patternsInv.getSlots(); i++) {
            if (this.patternsInv.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void rebuildPatterns() {
        final World world = this.getLevel();
        if (world == null) {
            return;
        }

        final List<ICraftingPatternDetails> list = new ArrayList<>();
        for (int i = 0; i < this.patternsInv.getSlots(); i++) {
            final ItemStack stack = this.patternsInv.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }

            final ICraftingPatternDetails details = Api.instance().crafting().decodePattern(stack, world);
            if (details != null) {
                list.add(details);
            }
        }

        this.patterns = list.isEmpty()
                ? Collections.<ICraftingPatternDetails>emptyList()
                : Collections.unmodifiableList(list);
        this.patternsDirty = false;
    }

    private List<ICraftingPatternDetails> getAvailablePatterns() {
        if (this.patternsDirty) {
            this.rebuildPatterns();
        }
        return this.patterns;
    }

    private void postPatternChange() {
        final IGridNode node = this.getProxy().getNode();
        if (node != null && node.getGrid() != null) {
            node.getGrid().postEvent(new MENetworkCraftingPatternChange(this, node));
        }
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        for (final ICraftingPatternDetails details : this.getAvailablePatterns()) {
            helper.addCraftingOption(this, details);
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, CraftingInventory inv) {
        if (details == null || !this.getProxy().isActive()
                || !this.getAvailablePatterns().contains(details)) {
            return false;
        }

        for (final IAEItemStack output : details.getOutputs()) {
            this.pendingOutputs.add(output.copy());
        }

        this.saveChanges();
        return true;
    }

    @Override
    public boolean pushBatch(ICraftingPatternDetails details, long crafts,
                             IItemList<IAEItemStack> outputs,
                             IItemList<IAEItemStack> containerItems) {
        if (crafts <= 0L || details == null || !this.getProxy().isActive()
                || !this.getAvailablePatterns().contains(details)) {
            return false;
        }

        for (final IAEItemStack output : outputs) {
            this.pendingOutputs.add(output.copy());
        }
        for (final IAEItemStack container : containerItems) {
            this.pendingOutputs.add(container.copy());
        }

        this.saveChanges();
        return true;
    }

    @Override
    public boolean isBusy() {
        return this.outputBlocked && !this.pendingOutputs.isEmpty();
    }

    @Override
    public void flushOutputs() {
        if (this.pendingOutputs.isEmpty()) {
            this.outputBlocked = false;
            return;
        }

        final IGridNode node = this.getProxy().getNode();
        final IGrid grid = node == null ? null : node.getGrid();
        if (grid == null || !this.getProxy().isActive()) {
            this.outputBlocked = true;
            return;
        }

        final IStorageGrid storageGrid = grid.getCache(IStorageGrid.class);
        if (storageGrid == null) {
            this.outputBlocked = true;
            return;
        }

        final IMEInventory<IAEItemStack> inventory = storageGrid.getInventory(
                Api.instance().storage().getStorageChannel(IItemStorageChannel.class));

        boolean blocked = false;
        final List<IAEItemStack> remaining = new ArrayList<>();
        for (final IAEItemStack stack : this.pendingOutputs) {
            final IAEItemStack rest = inventory.injectItems(stack.copy(), Actionable.MODULATE, this.actionSource);
            if (rest != null && rest.getStackSize() > 0L) {
                remaining.add(rest);
                blocked = true;
            }
        }

        this.pendingOutputs.resetStatus();
        for (final IAEItemStack stack : remaining) {
            this.pendingOutputs.add(stack);
        }

        this.outputBlocked = blocked;
        this.saveChanges();
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        final TickRateModulation result = super.tickingRequest(node, ticksSinceLastCall);

        if (this.patternsDirty) {
            this.rebuildPatterns();
            this.postPatternChange();
        }

        if (!this.pendingOutputs.isEmpty()) {
            this.flushOutputs();
        }

        return result;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (inv == this.patternsInv) {
            this.patternsDirty = true;
            this.saveChanges();
            this.postPatternChange();
            return;
        }
        super.onChangeInventory(inv, slot, mc, removed, added);
    }

    @Override
    public void onReady() {
        super.onReady();
        this.patternsDirty = true;
        this.postPatternChange();
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.patternsInv.writeToNBT(data, NBT_PATTERNS);

        if (!this.pendingOutputs.isEmpty()) {
            final ListNBT list = new ListNBT();
            for (final IAEItemStack stack : this.pendingOutputs) {
                final CompoundNBT entry = new CompoundNBT();
                stack.writeToNBT(entry);
                list.add(entry);
            }
            data.put(NBT_PENDING, list);
        }

        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        this.patternsInv.readFromNBT(data, NBT_PATTERNS);

        this.pendingOutputs.resetStatus();
        if (data.contains(NBT_PENDING)) {
            final ListNBT list = data.getList(NBT_PENDING, 10);
            for (int i = 0; i < list.size(); i++) {
                final IAEItemStack stack = AEItemStack.fromNBT(list.getCompound(i));
                if (stack != null && stack.getStackSize() > 0L) {
                    this.pendingOutputs.add(stack);
                }
            }
        }

        this.patternsDirty = true;
        super.load(state, data);
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (int i = 0; i < this.patternsInv.getSlots(); i++) {
            final ItemStack stack = this.patternsInv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        for (final IAEItemStack stack : this.pendingOutputs) {
            final ItemStack definition = stack.getDefinition();
            final int maxStack = Math.max(1, definition.getMaxStackSize());
            long amount = stack.getStackSize();
            while (amount > 0L) {
                final int count = (int) Math.min((long) maxStack, amount);
                final ItemStack drop = definition.copy();
                drop.setCount(count);
                drops.add(drop);
                amount -= count;
            }
        }
    }

    private final class PatternFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return isSupportedPattern(stack, TileQuantumCPU.this.getLevel());
        }
    }
}
