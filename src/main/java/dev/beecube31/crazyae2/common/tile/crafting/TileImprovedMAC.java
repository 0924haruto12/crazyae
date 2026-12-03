package dev.beecube31.crazyae2.common.tile.crafting;

import appeng.api.config.Actionable;
import appeng.api.config.Upgrades;
import appeng.api.implementations.IPowerChannelState;
import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.crafting.ICraftingProviderHelper;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkCraftingPatternChange;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.storage.IStorageGrid;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IItemStorageChannel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.api.util.IConfigManager;
import appeng.container.ContainerNull;
import appeng.core.Api;
import appeng.core.settings.TickRates;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.tile.grid.AENetworkInvTileEntity;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.Platform;
import appeng.util.inv.filter.IAEItemFilter;
import appeng.util.inv.InvOperation;
import appeng.util.item.AEItemStack;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

/**
 * Improved molecular assembler: accepts crafting patterns pushed by the
 * crafting CPU and injects finished results straight into the ME network.
 *
 * <p>AE2's own assembler works from a single pattern and a crafting progress
 * timer. This machine queues whole crafting jobs instead, scales the number of
 * jobs it can finish per tick with stacks cards and does not require a pattern
 * inside the machine.</p>
 */
public class TileImprovedMAC extends AENetworkInvTileEntity
        implements IUpgradeableHost, IGridTickable, ICraftingProvider, IPowerChannelState {
    public static final int PATTERN_SLOTS = 45;
    public static final int UPGRADE_SLOTS = 5;

    private final AppEngInternalInventory patternsInv;
    private final CrazyUpgradeInventory upgrades;
    private final IActionSource actionSource;
    private final Deque<Job> activeJobs = new ArrayDeque<>();
    private final List<ICraftingPatternDetails> craftingList = new ArrayList<>();

    private int craftsPerTick = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTickBase;
    private boolean clientActive = false;

    public TileImprovedMAC() {
        super(TileEntities.IMPROVED_MAC.get());
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(32.0);

        this.patternsInv = new AppEngInternalInventory(this, PATTERN_SLOTS, 1);
        this.patternsInv.setFilter(new PatternFilter());
        this.upgrades = new CrazyUpgradeInventory(this, UPGRADE_SLOTS);
        this.actionSource = new MachineSource(this);
    }

    // ------------------------------------------------------------------
    // Crafting provider
    // ------------------------------------------------------------------

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        if (!this.getProxy().isActive()) {
            return;
        }

        for (ICraftingPatternDetails details : this.craftingList) {
            if (details.isCraftable()) {
                details.setPriority(0);
                helper.addCraftingOption(this, details);
            }
        }
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, CraftingInventory table) {
        if (details == null || !details.isCraftable() || this.isBusy() || !this.getProxy().isActive()) {
            return false;
        }

        int size = Math.min(9, table.getContainerSize());
        ItemStack[] grid = new ItemStack[9];
        for (int i = 0; i < 9; i++) {
            grid[i] = i < size ? table.getItem(i).copy() : ItemStack.EMPTY;
        }

        this.activeJobs.addLast(new Job(details, grid));
        this.wakeDevice();
        return true;
    }

    @Override
    public boolean isBusy() {
        return this.activeJobs.size() >= CrazyAEConfig.improvedMolecularAssemblerMaxQueueSize;
    }

    // ------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(1, 20, this.activeJobs.isEmpty(), true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (!this.getProxy().isActive()) {
            return this.activeJobs.isEmpty() ? TickRateModulation.SLEEP : TickRateModulation.SLOWER;
        }

        int processed = 0;
        Iterator<Job> iterator = this.activeJobs.iterator();
        while (iterator.hasNext() && processed < this.craftsPerTick) {
            if (!this.processJob(iterator.next())) {
                break;
            }
            iterator.remove();
            processed++;
        }

        return this.activeJobs.isEmpty() ? TickRateModulation.SLEEP : TickRateModulation.URGENT;
    }

    private boolean processJob(Job job) {
        World world = this.getLevel();
        if (world == null) {
            return false;
        }

        CraftingInventory grid = new CraftingInventory(new ContainerNull(), 3, 3);
        for (int i = 0; i < 9; i++) {
            grid.setItem(i, job.grid[i] == null ? ItemStack.EMPTY : job.grid[i].copy());
        }

        ItemStack output = job.details.getOutput(grid, world);
        if (output.isEmpty()) {
            // The pattern can no longer produce anything: drop the job.
            return true;
        }

        List<IAEItemStack> toInsert = new ArrayList<>();
        toInsert.add(AEItemStack.fromItemStack(output));
        for (int i = 0; i < 9; i++) {
            ItemStack containerItem = Platform.getContainerItem(grid.getItem(i));
            if (!containerItem.isEmpty()) {
                toInsert.add(AEItemStack.fromItemStack(containerItem));
            }
        }

        try {
            IStorageGrid storage = this.getProxy().getStorage();
            IMEMonitor<IAEItemStack> monitor =
                    storage.getInventory(Api.instance().storage().getStorageChannel(IItemStorageChannel.class));
            IEnergySource energy = this.getProxy().getEnergy();

            for (IAEItemStack stack : toInsert) {
                IAEItemStack leftover = monitor.injectItems(stack.copy(), Actionable.SIMULATE, this.actionSource);
                if (leftover != null && leftover.getStackSize() > 0) {
                    // Network is full: keep the job and retry next tick.
                    return false;
                }
            }

            for (IAEItemStack stack : toInsert) {
                Platform.poweredInsert(energy, monitor, stack.copy(), this.actionSource);
            }
            return true;
        } catch (GridAccessException ignored) {
            return false;
        }
    }

    private void wakeDevice() {
        try {
            this.getProxy().getTick().wakeDevice(this.getProxy().getNode());
        } catch (GridAccessException ignored) {
        }
    }

    public int getCraftsPerTick() {
        return this.craftsPerTick;
    }

    private void updateCraftsPerTick() {
        int stacks = this.upgrades.getInstalledCustom(CrazyUpgradeType.STACKS);
        int base;
        switch (stacks) {
            case 1:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTick1;
                break;
            case 2:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTick2;
                break;
            case 3:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTick3;
                break;
            case 4:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTick4;
                break;
            case 5:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTick5;
                break;
            default:
                base = CrazyAEConfig.improvedMolecularAssemblerCraftsPerTickBase;
                break;
        }

        // AE2 speed cards are not the primary scaling card here, but they are
        // advertised for this machine, so let each one add a single extra craft.
        this.craftsPerTick = base + this.upgrades.getInstalledUpgrades(Upgrades.SPEED);
    }

    private void updateCraftingList() {
        World world = this.getLevel();
        this.craftingList.clear();

        if (world != null && !world.isClientSide()) {
            for (int i = 0; i < this.patternsInv.getSlots(); i++) {
                ItemStack stack = this.patternsInv.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }

                ICraftingPatternDetails details = Api.instance().crafting().decodePattern(stack, world);
                if (details != null) {
                    this.craftingList.add(details);
                }
            }

            this.postPatternChange();
        }
    }

    private void postPatternChange() {
        try {
            this.getProxy().getGrid()
                    .postEvent(new MENetworkCraftingPatternChange(this, this.getProxy().getNode()));
        } catch (GridAccessException ignored) {
        }
    }

    // ------------------------------------------------------------------
    // Tile plumbing
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.patternsInv;
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("upgrades".equals(name)) {
            return this.upgrades;
        }
        return "patterns".equals(name) ? this.patternsInv : null;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (inv == this.patternsInv) {
            this.updateCraftingList();
            this.wakeDevice();
        } else if (inv == this.upgrades) {
            this.updateCraftsPerTick();
            this.wakeDevice();
        }
        this.saveChanges();
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateCraftsPerTick();
        this.updateCraftingList();
    }

    @Override
    public void gridChanged() {
        this.postPatternChange();
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.COVERED;
    }

    @Nonnull
    @Override
    public DimensionalCoord getLocation() {
        return new DimensionalCoord(this);
    }

    @Override
    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.upgrades.getInstalledUpgrades(upgrade);
    }

    @Override
    public TileEntity getTile() {
        return this;
    }

    @Override
    public IConfigManager getConfigManager() {
        return null;
    }

    public boolean isActive() {
        if (this.getLevel() != null && !this.getLevel().isClientSide()) {
            return this.getProxy().isActive();
        }
        return this.clientActive;
    }

    @Override
    public boolean isPowered() {
        if (this.getLevel() != null && !this.getLevel().isClientSide()) {
            return this.getProxy().isPowered();
        }
        return this.clientActive;
    }

    @MENetworkEventSubscribe
    public void onPowerEvent(MENetworkPowerStatusChange change) {
        this.markForUpdate();
    }

    @MENetworkEventSubscribe
    public void onChannelEvent(MENetworkChannelsChanged change) {
        this.markForUpdate();
    }

    @Override
    protected void writeToStream(@Nonnull PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeBoolean(this.getProxy().isActive());
    }

    @Override
    protected boolean readFromStream(@Nonnull PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);
        boolean active = data.readBoolean();
        if (this.clientActive != active) {
            this.clientActive = active;
            changed = true;
        }
        return changed;
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.upgrades.writeToNBT(data, "upgrades");

        ListNBT jobs = new ListNBT();
        for (Job job : this.activeJobs) {
            CompoundNBT entry = new CompoundNBT();
            entry.put("pattern", job.details.getPattern().save(new CompoundNBT()));

            ListNBT grid = new ListNBT();
            for (int i = 0; i < 9; i++) {
                CompoundNBT slot = new CompoundNBT();
                ItemStack stack = job.grid[i];
                if (stack != null && !stack.isEmpty()) {
                    stack.save(slot);
                }
                grid.add(slot);
            }
            entry.put("grid", grid);
            jobs.add(entry);
        }
        data.put("jobs", jobs);

        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.upgrades.readFromNBT(data, "upgrades");
        this.updateCraftsPerTick();

        this.activeJobs.clear();
        ListNBT jobs = data.getList("jobs", 10);
        for (int i = 0; i < jobs.size(); i++) {
            CompoundNBT entry = jobs.getCompound(i);
            ItemStack pattern = ItemStack.of(entry.getCompound("pattern"));
            if (pattern.isEmpty()) {
                continue;
            }

            ICraftingPatternDetails details = Api.instance().crafting().decodePattern(pattern, this.getLevel());
            if (details == null) {
                continue;
            }

            ItemStack[] grid = new ItemStack[9];
            ListNBT gridTag = entry.getList("grid", 10);
            for (int slot = 0; slot < 9; slot++) {
                grid[slot] = slot < gridTag.size() ? ItemStack.of(gridTag.getCompound(slot)) : ItemStack.EMPTY;
            }
            this.activeJobs.addLast(new Job(details, grid));
        }

        this.updateCraftingList();
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (int i = 0; i < this.upgrades.getSlots(); i++) {
            ItemStack stack = this.upgrades.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        // Queued jobs still own their crafting inputs, so drop them as well.
        for (Job job : this.activeJobs) {
            for (int i = 0; i < job.grid.length; i++) {
                ItemStack stack = job.grid[i];
                if (stack != null && !stack.isEmpty()) {
                    drops.add(stack);
                }
            }
        }
    }

    private static final class Job {
        private final ICraftingPatternDetails details;
        private final ItemStack[] grid;

        private Job(ICraftingPatternDetails details, ItemStack[] grid) {
            this.details = details;
            this.grid = grid;
        }
    }

    private static final class PatternFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, @Nonnull ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            return stack.getItem() instanceof appeng.items.misc.EncodedPatternItem;
        }
    }
}
