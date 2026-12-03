package dev.beecube31.crazyae2.common.tile.trashcans;

import appeng.api.config.FuzzyMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.implementations.IUpgradeableHost;
import appeng.api.networking.GridFlags;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.api.util.IConfigManager;
import appeng.me.GridAccessException;
import appeng.me.helpers.MachineSource;
import appeng.util.ConfigManager;
import appeng.util.IConfigManagerHost;
import appeng.util.inv.InvOperation;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.tile.base.CrazyAENetworkInvOCTile;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Shared network + upgrade plumbing for the three CrazyAE trashcans.
 */
public abstract class TileTrashcanBase extends CrazyAENetworkInvOCTile
        implements IUpgradeableHost, IConfigManagerHost, IGridTickable {
    public static final int CONFIG_SLOTS = 72;
    public static final int UPGRADE_SLOTS = 4;

    protected final TrashcanType kind;
    protected final IActionSource actionSource;
    protected final ConfigManager configManager;
    protected final CrazyUpgradeInventory upgrades;

    protected TileTrashcanBase(TileEntityType<?> type, TrashcanType kind) {
        super(type);
        this.kind = kind;
        this.actionSource = new MachineSource(this);
        this.configManager = new ConfigManager(this);
        this.upgrades = new CrazyUpgradeInventory(this, UPGRADE_SLOTS);

        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(4.0D);

        this.configManager.registerSetting(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.configManager.registerSetting(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
    }

    public TrashcanType getKind() {
        return this.kind;
    }

    public CrazyUpgradeInventory getUpgrades() {
        return this.upgrades;
    }

    protected int getBaseOperationsPerTick() {
        return 32;
    }

    /**
     * Operations performed per tick. Every stacks card multiplies the base by
     * four; speed cards add another doubling per card.
     */
    public int getOperationsPerTick() {
        int stacks = this.upgrades.getInstalledCustom(CrazyUpgradeType.STACKS);
        int improved = this.upgrades.getInstalledCustom(CrazyUpgradeType.IMPROVED_SPEED);
        int advanced = this.upgrades.getInstalledCustom(CrazyUpgradeType.ADVANCED_SPEED);
        int aeSpeed = this.upgrades.getInstalledUpgrades(Upgrades.SPEED);

        long operations = this.getBaseOperationsPerTick();
        operations <<= 2 * Math.min(stacks, CrazyUpgradeType.STACKS.getMaxInstalled());
        operations <<= Math.min(improved, CrazyUpgradeType.IMPROVED_SPEED.getMaxInstalled());
        operations <<= 3 * Math.min(advanced, CrazyUpgradeType.ADVANCED_SPEED.getMaxInstalled());
        operations <<= Math.min(aeSpeed, 4);

        return (int) Math.min(Integer.MAX_VALUE, operations);
    }

    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.upgrades.getInstalledUpgrades(upgrade);
    }

    public int getInstalledCustomUpgrades(CrazyUpgradeType type) {
        return this.upgrades.getInstalledCustom(type);
    }

    public abstract boolean hasWork();

    protected abstract TickRateModulation doVoidWork(int ticksSinceLastCall);

    @Override
    public IConfigManager getConfigManager() {
        return this.configManager;
    }

    @Nonnull
    @Override
    public DimensionalCoord getLocation() {
        return new DimensionalCoord(this);
    }

    @Override
    public void updateSetting(IConfigManager manager, Settings settingName, Enum<?> newValue) {
        this.saveChanges();
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("upgrades".equals(name)) {
            return this.upgrades;
        }
        return null;
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.SMART;
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        boolean sleeping = !this.hasWork();
        return new TickingRequest(1, 20, sleeping, true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (!this.getProxy().isActive()) {
            return TickRateModulation.SLOWER;
        }
        if (!this.hasWork()) {
            return TickRateModulation.SLEEP;
        }
        return this.doVoidWork(ticksSinceLastCall);
    }

    protected void alertTickManager() {
        this.saveChanges();
        IGridNode node = this.getProxy().getNode();
        if (node == null) {
            return;
        }
        try {
            this.getProxy().getTick().wakeDevice(node);
        } catch (GridAccessException ignored) {
        }
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removedStack,
                                  ItemStack newStack) {
        this.saveChanges();
        if (inv == this.upgrades) {
            this.alertTickManager();
        }
    }

    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.configManager.writeToNBT(data);
        data.putInt("trashcanType", this.kind.ordinal());
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.configManager.readFromNBT(data);
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        for (int i = 0; i < this.upgrades.getSlots(); i++) {
            ItemStack stack = this.upgrades.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
