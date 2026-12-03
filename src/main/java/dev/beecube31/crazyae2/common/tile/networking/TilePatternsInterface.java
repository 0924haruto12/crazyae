package dev.beecube31.crazyae2.common.tile.networking;

import appeng.api.config.Upgrades;
import appeng.api.implementations.IPowerChannelState;
import appeng.api.networking.GridFlags;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProviderHelper;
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
import appeng.tile.inventory.AppEngInternalInventory;
import dev.beecube31.crazyae2.common.blocks.networking.BlockPatternsInterface;
import dev.beecube31.crazyae2.common.interfaces.PatternsInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PatternsInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.inventory.CraftingInventory;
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
import javax.annotation.Nullable;
import java.io.IOException;
import java.util.EnumSet;
import java.util.List;

/**
 * Patterns interface block: 72 encoded pattern slots, a nine slot return buffer
 * and directional pattern pushing.
 */
public class TilePatternsInterface extends AENetworkInvTileEntity
        implements PatternsInterfaceHost, IGridTickable, IPowerChannelState {
    public static final int PATTERN_SLOTS = PatternsInterfaceLogic.PATTERN_SLOTS;
    public static final int RETURN_SLOTS = PatternsInterfaceLogic.RETURN_SLOTS;

    private final PatternsInterfaceLogic logic;
    private BlockPatternsInterface.PushDirection pushDirection = BlockPatternsInterface.PushDirection.ALL;
    private boolean clientActive;

    public TilePatternsInterface() {
        super(TileEntities.PATTERNS_INTERFACE.get());
        this.getProxy().setFlags(GridFlags.REQUIRE_CHANNEL);
        this.getProxy().setIdlePowerUsage(1.0);
        this.logic = new PatternsInterfaceLogic(this);
    }

    @Override
    public AppEngInternalInventory getPatterns() {
        return this.logic.getPatterns();
    }

    @Override
    public AppEngInternalInventory getReturnInv() {
        return this.logic.getReturnInv();
    }

    @Override
    public EnumSet<Direction> getTargets() {
        Direction facing = this.getPushDirection().getFacing();
        return facing == null ? EnumSet.allOf(Direction.class) : EnumSet.of(facing);
    }

    @Override
    public TileEntity getTileEntity() {
        return this;
    }

    @Override
    public IItemHandler getInternalInventory() {
        return this.logic.getPatterns();
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("patterns".equals(name)) {
            return this.logic.getPatterns();
        }
        if ("upgrades".equals(name)) {
            return this.logic.getUpgrades();
        }
        return "returnInv".equals(name) ? this.logic.getReturnInv() : null;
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
        return new ItemStack(Blocks.PATTERNS_INTERFACE.get());
    }

    @Override
    public ContainerType<?> getContainerType() {
        return Containers.PATTERNS_INTERFACE.get();
    }

    // ------------------------------------------------------------------
    // Crafting provider
    // ------------------------------------------------------------------

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        this.logic.provideCrafting(helper);
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, CraftingInventory table) {
        return this.logic.pushPattern(details, table);
    }

    @Override
    public boolean isBusy() {
        return this.logic.isBusy();
    }

    // ------------------------------------------------------------------
    // Push direction
    // ------------------------------------------------------------------

    public BlockPatternsInterface.PushDirection getPushDirection() {
        if (this.getLevel() != null) {
            BlockState state = this.getLevel().getBlockState(this.worldPosition);
            if (state.getBlock() instanceof BlockPatternsInterface) {
                return state.getValue(BlockPatternsInterface.PUSH_DIRECTION);
            }
        }
        return this.pushDirection;
    }

    public void setPushDirection(BlockPatternsInterface.PushDirection direction) {
        this.pushDirection = direction;

        if (this.getLevel() != null && !this.getLevel().isClientSide()) {
            BlockState state = this.getLevel().getBlockState(this.worldPosition);
            if (state.getBlock() instanceof BlockPatternsInterface
                    && state.getValue(BlockPatternsInterface.PUSH_DIRECTION) != direction) {
                this.getLevel().setBlockAndUpdate(this.worldPosition,
                        state.setValue(BlockPatternsInterface.PUSH_DIRECTION, direction));
            }
        }

        this.configureNodeSides();
        this.markForUpdate();
        this.saveChanges();
    }

    public void setPushDirection(Direction axis) {
        BlockPatternsInterface.PushDirection current = this.getPushDirection();
        Direction facing = current.getFacing();
        BlockPatternsInterface.PushDirection next =
                facing == axis ? BlockPatternsInterface.PushDirection.ALL
                        : BlockPatternsInterface.PushDirection.fromFacing(axis);
        this.setPushDirection(next);
    }

    @Nullable
    public Direction getPushDirectionFacing() {
        return this.getPushDirection().getFacing();
    }

    private void configureNodeSides() {
        Direction facing = this.getPushDirection().getFacing();
        if (facing == null) {
            this.getProxy().setValidSides(EnumSet.allOf(Direction.class));
        } else {
            this.getProxy().setValidSides(EnumSet.complementOf(EnumSet.of(facing)));
        }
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
    // Ticking / network state
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull appeng.api.networking.IGridNode node) {
        return new TickingRequest(5, 120, false, true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull appeng.api.networking.IGridNode node, int ticksSinceLastCall) {
        return this.logic.tickingRequest(node, ticksSinceLastCall);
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
    protected void writeToStream(@Nonnull PacketBuffer data) throws IOException {
        super.writeToStream(data);
        data.writeByte(this.pushDirection.ordinal());
        data.writeBoolean(this.getProxy().isActive());
    }

    @Override
    protected boolean readFromStream(@Nonnull PacketBuffer data) throws IOException {
        boolean changed = super.readFromStream(data);
        BlockPatternsInterface.PushDirection direction =
                BlockPatternsInterface.PushDirection.byIndex(data.readByte());
        if (this.pushDirection != direction) {
            this.pushDirection = direction;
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
        data.putByte("pushDirection", (byte) this.getPushDirection().ordinal());
        this.logic.save(data, false);
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.pushDirection = BlockPatternsInterface.PushDirection.byIndex(data.getByte("pushDirection"));
        // The block state is the authoritative, synced value once the tile exists.
        this.pushDirection = this.getPushDirection();
        this.logic.load(data, false);
    }

    @Override
    public void getDrops(World world, BlockPos pos, List<ItemStack> drops) {
        super.getDrops(world, pos, drops);

        for (int i = 0; i < this.logic.getReturnInv().getSlots(); i++) {
            ItemStack stack = this.logic.getReturnInv().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
