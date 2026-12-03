package dev.beecube31.crazyae2.common.tile.networking;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.config.Upgrades;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.definitions.IMaterials;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.core.Api;
import appeng.me.GridAccessException;
import appeng.tile.grid.AENetworkPowerTileEntity;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.Platform;
import appeng.util.helpers.ItemHandlerUtil;
import appeng.util.inv.InvOperation;
import appeng.util.inv.WrapperChainedItemHandler;
import appeng.util.inv.filter.IAEItemFilter;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.List;

/**
 * Big crystal charger: 18 independent charging slots that convert certus
 * quartz into charged certus quartz and charge any {@link IAEItemPowerStorage}
 * item, scaled by AE2 speed cards and the CrazyAE improved/advanced speed and
 * stacks cards.
 */
public class TileBigCrystalCharger extends AENetworkPowerTileEntity implements IGridTickable {
    public static final int SLOTS = 18;
    public static final int UPGRADE_SLOTS = 5;
    public static final double POWER_PER_CRYSTAL = 160.0D;
    private static final int MAX_PROGRESS = 100;

    private final AppEngInternalInventory inputInv =
            new AppEngInternalInventory(this, SLOTS, 64, new ChargerInputFilter());
    private final AppEngInternalInventory outputInv =
            new AppEngInternalInventory(this, SLOTS, 64, new ChargerOutputFilter());
    private final IItemHandler combinedInv = new WrapperChainedItemHandler(this.inputInv, this.outputInv);
    private final CrazyUpgradeInventory upgrades;

    private int progress = 0;
    private boolean clientActive = false;

    public TileBigCrystalCharger() {
        super(TileEntities.IMPROVED_CRYSTAL_CHARGER.get());
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(16.0D);
        this.setInternalMaxPower(1600.0D);
        this.upgrades = new CrazyUpgradeInventory(this, UPGRADE_SLOTS);
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.COVERED;
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.combinedInv;
    }

    public IItemHandler getInputInventory() {
        return this.inputInv;
    }

    public IItemHandler getOutputInventory() {
        return this.outputInv;
    }

    public CrazyUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    public int getProgress() {
        return this.progress;
    }

    public boolean isActive() {
        if (this.level != null && !this.level.isClientSide()) {
            return this.getProxy().isActive();
        }
        return this.clientActive;
    }

    @Nonnull
    @Override
    protected IItemHandler getItemHandlerForSide(@Nonnull net.minecraft.util.Direction facing) {
        return this.inputInv;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (inv == this.inputInv) {
            this.updateTask();
        }
        if (inv == this.upgrades) {
            this.saveChanges();
        }
    }

    private void updateTask() {
        IGridNode node = this.getProxy().getNode();
        if (node == null) {
            return;
        }

        try {
            if (this.hasWork()) {
                this.getProxy().getTick().wakeDevice(node);
            } else {
                this.getProxy().getTick().sleepDevice(node);
            }
        } catch (GridAccessException ignored) {
        }
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.upgrades.writeToNBT(data, "upgrades");
        data.putInt("progress", this.progress);
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.upgrades.readFromNBT(data, "upgrades");
        this.progress = data.getInt("progress");
    }

    @Override
    protected void writeToStream(@Nonnull PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeBoolean(this.getProxy().isActive());
        data.writeInt(this.progress);
    }

    @Override
    protected boolean readFromStream(@Nonnull PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);

        boolean active = data.readBoolean();
        if (this.clientActive != active) {
            this.clientActive = active;
            changed = true;
        }

        int newProgress = data.readInt();
        if (this.progress != newProgress) {
            this.progress = newProgress;
            changed = true;
        }
        return changed;
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(1, 1, !this.hasWork(), true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (!this.getProxy().isActive() || !this.hasWork()) {
            return TickRateModulation.SLEEP;
        }

        boolean didWork = this.chargeItems();

        this.progress += this.getProgressPerTick();
        if (this.progress >= MAX_PROGRESS) {
            this.progress = 0;
            didWork |= this.convertCrystals();
        }

        if (didWork) {
            this.markForUpdate();
            return TickRateModulation.URGENT;
        }
        return this.hasWork() ? TickRateModulation.SAME : TickRateModulation.SLEEP;
    }

    private boolean hasWork() {
        return !ItemHandlerUtil.isEmpty(this.inputInv);
    }

    /**
     * Charges every chargeable item in place. Returns true if any item received
     * energy.
     */
    private boolean chargeItems() {
        boolean didWork = false;
        double rate = this.getChargeRate();

        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = this.inputInv.getStackInSlot(slot);
            if (stack.isEmpty() || !Platform.isChargeable(stack)) {
                continue;
            }

            IAEItemPowerStorage storage = (IAEItemPowerStorage) stack.getItem();
            double missing = storage.getAEMaxPower(stack) - storage.getAECurrentPower(stack);
            if (missing <= 0.0D) {
                continue;
            }

            double extracted = this.extractNetworkPower(Math.min(rate, missing));
            if (extracted <= 0.0D) {
                continue;
            }

            double accepted = storage.injectAEPower(stack, extracted, Actionable.MODULATE);
            if (accepted > 0.0D) {
                didWork = true;
            }
        }

        return didWork;
    }

    /**
     * Converts certus quartz into charged certus quartz. Each finished job
     * converts up to {@code outputItemsPerJob} crystals.
     */
    private boolean convertCrystals() {
        IMaterials materials = Api.instance().definitions().materials();
        boolean didWork = false;
        int remaining = this.getItemsPerJob();

        for (int slot = 0; slot < SLOTS && remaining > 0; slot++) {
            ItemStack stack = this.inputInv.getStackInSlot(slot);
            if (stack.isEmpty() || !materials.certusQuartzCrystal().isSameAs(stack)) {
                continue;
            }

            ItemStack charged = materials.certusQuartzCrystalCharged().maybeStack(1).orElse(ItemStack.EMPTY);
            if (charged.isEmpty()) {
                continue;
            }

            int capacity = this.getOutputCapacity(slot, charged);
            int amount = Math.min(Math.min(capacity, stack.getCount()), remaining);
            if (amount <= 0) {
                continue;
            }

            double available = this.extractNetworkPower(amount * POWER_PER_CRYSTAL);
            int affordable = (int) (available / POWER_PER_CRYSTAL);
            amount = Math.min(amount, affordable);
            if (amount <= 0) {
                continue;
            }

            ItemStack toInsert = charged.copy();
            toInsert.setCount(amount);
            ItemStack leftover = this.outputInv.insertItem(slot, toInsert, false);
            int converted = amount - leftover.getCount();
            if (converted <= 0) {
                continue;
            }

            this.inputInv.extractItem(slot, converted, false);
            remaining -= converted;
            didWork = true;
        }

        return didWork;
    }

    private int getOutputCapacity(int slot, ItemStack charged) {
        ItemStack existing = this.outputInv.getStackInSlot(slot);
        if (existing.isEmpty()) {
            return Math.min(charged.getMaxStackSize(), this.outputInv.getSlotLimit(slot));
        }
        if (!existing.sameItem(charged)) {
            return 0;
        }
        return Math.max(0, this.outputInv.getSlotLimit(slot) - existing.getCount());
    }

    private double extractNetworkPower(double amount) {
        if (amount <= 0.0D) {
            return 0.0D;
        }

        double extracted = this.extractAEPower(amount, Actionable.MODULATE, PowerMultiplier.CONFIG);
        if (extracted < amount) {
            try {
                extracted += this.getProxy().getEnergy()
                        .extractAEPower(amount - extracted, Actionable.MODULATE, PowerMultiplier.ONE);
            } catch (GridAccessException ignored) {
            }
        }
        return extracted;
    }

    private double getChargeRate() {
        ItemStack first = ItemStack.EMPTY;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = this.inputInv.getStackInSlot(i);
            if (!stack.isEmpty() && Platform.isChargeable(stack)) {
                first = stack;
                break;
            }
        }

        double base = first.isEmpty() ? 160.0D : Api.instance().registries().charger().getChargeRate(first.getItem());
        return base * this.getSpeedMultiplier();
    }

    private int getSpeedMultiplier() {
        int speed = this.upgrades.getInstalledUpgrades(Upgrades.SPEED)
                + this.upgrades.getInstalledCustom(CrazyUpgradeType.IMPROVED_SPEED)
                + 3 * this.upgrades.getInstalledCustom(CrazyUpgradeType.ADVANCED_SPEED);
        return 1 << Math.min(speed, 8);
    }

    private int getProgressPerTick() {
        int speed = this.upgrades.getInstalledUpgrades(Upgrades.SPEED)
                + this.upgrades.getInstalledCustom(CrazyUpgradeType.IMPROVED_SPEED);
        if (this.upgrades.getInstalledCustom(CrazyUpgradeType.ADVANCED_SPEED) > 0) {
            return MAX_PROGRESS;
        }
        return Math.min(MAX_PROGRESS, 25 + 25 * speed);
    }

    private int getItemsPerJob() {
        switch (this.upgrades.getInstalledCustom(CrazyUpgradeType.STACKS)) {
            case 1:
                return 64;
            case 2:
                return 192;
            case 3:
                return 384;
            case 4:
                return 768;
            default:
                return 1;
        }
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
    }

    private static class ChargerInputFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            if (stack.isEmpty()) {
                return false;
            }
            if (Platform.isChargeable(stack)) {
                return true;
            }
            return Api.instance().definitions().materials().certusQuartzCrystal().isSameAs(stack);
        }
    }

    private static class ChargerOutputFilter implements IAEItemFilter {
        @Override
        public boolean allowExtract(IItemHandler inv, int slot, int amount) {
            return true;
        }

        @Override
        public boolean allowInsert(IItemHandler inv, int slot, ItemStack stack) {
            return !stack.isEmpty()
                    && Api.instance().definitions().materials().certusQuartzCrystalCharged().isSameAs(stack);
        }
    }
}
