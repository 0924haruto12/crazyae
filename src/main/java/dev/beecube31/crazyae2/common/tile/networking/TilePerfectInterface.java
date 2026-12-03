package dev.beecube31.crazyae2.common.tile.networking;

import appeng.api.config.Actionable;
import appeng.api.config.Upgrades;
import appeng.api.implementations.IPowerChannelState;
import appeng.api.networking.GridFlags;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.events.MENetworkChannelsChanged;
import appeng.api.networking.events.MENetworkEventSubscribe;
import appeng.api.networking.events.MENetworkPowerStatusChange;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.api.util.DimensionalCoord;
import appeng.api.util.IConfigManager;
import appeng.tile.grid.AENetworkInvTileEntity;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.tile.inventory.AppEngInternalInventory;
import dev.beecube31.crazyae2.common.interfaces.PerfectInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PerfectInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;

/**
 * Perfect interface block. It exposes 36 configuration and 36 storage slots and
 * keeps the configured stock in place, exporting anything surplus to adjacent
 * inventories or the ME network.
 */
public class TilePerfectInterface extends AENetworkInvTileEntity
        implements PerfectInterfaceHost, IGridTickable, IPowerChannelState {
    public static final int SLOTS = PerfectInterfaceLogic.SLOTS;

    private final PerfectInterfaceLogic logic;
    private boolean omniDirectional = true;
    private boolean clientActive;

    public TilePerfectInterface() {
        super(TileEntities.PERFECT_INTERFACE.get());
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(1.0);
        this.logic = new PerfectInterfaceLogic(this);
    }

    // ------------------------------------------------------------------
    // Host contract
    // ------------------------------------------------------------------

    @Override
    public AppEngInternalAEInventory getConfig() {
        return this.logic.getConfig();
    }

    @Override
    public AppEngInternalInventory getStorage() {
        return this.logic.getStorage();
    }

    @Override
    public EnumSet<Direction> getTargets() {
        return this.omniDirectional ? EnumSet.allOf(Direction.class) : EnumSet.of(this.getForward());
    }

    @Override
    public TileEntity getTileEntity() {
        return this;
    }

    @Override
    public IItemHandler getInternalInventory() {
        return this.logic.getStorage();
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("config".equals(name)) {
            return this.logic.getConfig();
        }
        if ("upgrades".equals(name)) {
            return this.logic.getUpgrades();
        }
        return "storage".equals(name) ? this.logic.getStorage() : null;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, appeng.util.inv.InvOperation op,
                                  ItemStack removed, ItemStack added) {
        this.logic.onChangeInventory();
    }

    @Override
    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.logic.getInstalledUpgrades(upgrade);
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.logic.getConfigManager();
    }

    @Override
    public void updateSetting(IConfigManager manager, appeng.api.config.Settings settingName, Enum<?> newValue) {
        if (this.logic.getInstalledUpgrades(Upgrades.CRAFTING) == 0) {
            this.logic.cancelCrafting();
        }
        this.saveChanges();
    }

    @Override
    public TileEntity getTile() {
        return this;
    }

    @Override
    public int getPriority() {
        return this.logic.getPriority();
    }

    @Override
    public void setPriority(int newValue) {
        this.logic.setPriority(newValue);
        this.saveChanges();
    }

    @Override
    public ItemStack getItemStackRepresentation() {
        return new ItemStack(Blocks.PERFECT_INTERFACE.get());
    }

    @Override
    public ContainerType<?> getContainerType() {
        return Containers.PERFECT_INTERFACE.get();
    }

    @Override
    public com.google.common.collect.ImmutableSet<ICraftingLink> getRequestedJobs() {
        return this.logic.getRequestedJobs();
    }

    @Override
    public appeng.api.storage.data.IAEItemStack injectCraftedItems(ICraftingLink link,
                                                                   appeng.api.storage.data.IAEItemStack items,
                                                                   Actionable mode) {
        return this.logic.injectCraftedItems(link, items, mode);
    }

    @Override
    public void jobStateChange(ICraftingLink link) {
        this.logic.jobStateChange(link);
    }

    // ------------------------------------------------------------------
    // Orientation
    // ------------------------------------------------------------------

    public void setSide(Direction facing) {
        if (this.getLevel() == null || this.getLevel().isClientSide()) {
            return;
        }

        Direction newForward;
        if (!this.omniDirectional && this.getForward() == facing.getOpposite()) {
            newForward = facing;
        } else if (this.omniDirectional
                || (this.getForward() != facing && this.getForward() != facing.getOpposite())) {
            if (this.omniDirectional) {
                newForward = facing.getOpposite();
                this.omniDirectional = false;
            } else {
                newForward = appeng.util.Platform.rotateAround(this.getForward(), facing);
            }
        } else {
            this.omniDirectional = true;
            newForward = facing;
        }

        if (this.omniDirectional) {
            this.setOrientation(Direction.NORTH, Direction.UP);
        } else {
            Direction up = newForward == Direction.UP || newForward == Direction.DOWN ? Direction.NORTH : Direction.UP;
            this.setOrientation(newForward, up);
        }

        this.configureNodeSides();
        this.markForUpdate();
        this.saveChanges();
    }

    private void configureNodeSides() {
        if (this.omniDirectional) {
            this.getProxy().setValidSides(EnumSet.allOf(Direction.class));
        } else {
            this.getProxy().setValidSides(EnumSet.complementOf(EnumSet.of(this.getForward())));
        }
    }

    public boolean isOmniDirectional() {
        return this.omniDirectional;
    }

    @Override
    public void onReady() {
        this.configureNodeSides();
        super.onReady();
        this.logic.initialize();
    }

    @Override
    public void gridChanged() {
        this.logic.gridChanged();
    }

    // ------------------------------------------------------------------
    // Ticking
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull appeng.api.networking.IGridNode node) {
        return new TickingRequest(5, 120, false, true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull appeng.api.networking.IGridNode node, int ticksSinceLastCall) {
        return this.logic.tick(ticksSinceLastCall);
    }

    // ------------------------------------------------------------------
    // Network state
    // ------------------------------------------------------------------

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

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.SMART;
    }

    @Nonnull
    @Override
    public DimensionalCoord getLocation() {
        return new DimensionalCoord(this);
    }

    @Override
    protected void writeToStream(@Nonnull PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeBoolean(this.omniDirectional);
        data.writeBoolean(this.getProxy().isActive());
    }

    @Override
    protected boolean readFromStream(@Nonnull PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);
        boolean omni = data.readBoolean();
        if (this.omniDirectional != omni) {
            this.omniDirectional = omni;
            changed = true;
        }
        boolean active = data.readBoolean();
        if (this.clientActive != active) {
            this.clientActive = active;
            changed = true;
        }
        return changed;
    }

    // ------------------------------------------------------------------
    // Persistence
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        data.putBoolean("omniDirectional", this.omniDirectional);
        this.logic.save(data, false);
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.omniDirectional = data.getBoolean("omniDirectional");
        this.logic.load(data, false);
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (int i = 0; i < this.logic.getUpgrades().getSlots(); i++) {
            ItemStack stack = this.logic.getUpgrades().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        this.logic.addDrops(drops);
    }
}
