package dev.beecube31.crazyae2.common.tile.solars;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.IGridNode;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.events.MENetworkPowerStorage;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.me.GridAccessException;
import appeng.tile.grid.AENetworkTileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.world.World;

import javax.annotation.Nonnull;

public abstract class TileEnergyPanelBase extends AENetworkTileEntity implements IGridTickable, IAEPowerStorage {
    public double internalCurrentEnergy;
    private boolean isVisible;

    protected TileEnergyPanelBase(TileEntityType<?> type) {
        super(type);
        this.getProxy().setIdlePowerUsage(0);
        this.getProxy().setFlags();
    }

    protected abstract double getPowerPerTick();

    protected abstract double getPowerPerTickAtNight();

    protected abstract double getCapacity();

    @Override
    public double injectAEPower(double amount, @Nonnull Actionable actionable) {
        return 0;
    }

    @Override
    public double getAEMaxPower() {
        return this.getCapacity();
    }

    @Override
    public double getAECurrentPower() {
        return this.internalCurrentEnergy;
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Nonnull
    @Override
    public AccessRestriction getPowerFlow() {
        return AccessRestriction.READ;
    }

    @Override
    public double extractAEPower(double amount, @Nonnull Actionable mode, @Nonnull PowerMultiplier multiplier) {
        return multiplier.divide(this.extractAEPower(multiplier.multiply(amount), mode));
    }

    public double extractAEPower(double amount, @Nonnull Actionable mode) {
        if (mode == Actionable.SIMULATE) {
            return Math.min(this.internalCurrentEnergy, amount);
        }

        final boolean wasFull = this.internalCurrentEnergy >= this.getCapacity() - 0.001;
        if (wasFull && amount > 0) {
            try {
                this.getProxy().getGrid().postEvent(new MENetworkPowerStorage(
                        this, MENetworkPowerStorage.PowerEventType.REQUEST_POWER));
            } catch (GridAccessException ignored) {
            }
        }

        if (this.internalCurrentEnergy > amount) {
            this.internalCurrentEnergy -= amount;
            return amount;
        }

        amount = this.internalCurrentEnergy;
        this.internalCurrentEnergy = 0;
        return amount;
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.COVERED;
    }

    @Override
    public void load(BlockState state, CompoundNBT data) {
        super.load(state, data);
        this.internalCurrentEnergy = data.getDouble("internalCurrentEnergy");
    }

    @Override
    public CompoundNBT save(CompoundNBT data) {
        super.save(data);
        data.putDouble("internalCurrentEnergy", this.internalCurrentEnergy);
        return data;
    }

    @Override
    public void onReady() {
        super.onReady();
        this.updateVisibility();
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(1, 1, false, false);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        if (this.level.getGameTime() % 100 == 0) {
            this.updateVisibility();
        }

        if (this.isVisible) {
            this.makeEnergy();
        }
        this.sendEnergy();

        return TickRateModulation.SAME;
    }

    private void updateVisibility() {
        this.isVisible = this.level.dimension() != World.NETHER
                && this.level.getBlockState(this.worldPosition.above()).isAir();
    }

    public void makeEnergy() {
        if (this.level.isDay()) {
            this.internalCurrentEnergy += Math.min(this.getPowerPerTick(),
                    this.getCapacity() - this.internalCurrentEnergy);
        } else {
            this.internalCurrentEnergy += Math.min(this.getPowerPerTickAtNight(),
                    this.getCapacity() - this.internalCurrentEnergy);
        }
    }

    public void sendEnergy() {
        try {
            final IEnergyGrid grid = this.getProxy().getEnergy();
            final double overFlow = grid.injectPower(this.internalCurrentEnergy, Actionable.SIMULATE);
            grid.injectPower(Math.max(0.0, this.internalCurrentEnergy - overFlow), Actionable.MODULATE);
            this.internalCurrentEnergy = overFlow;
        } catch (GridAccessException ignored) {
        }
    }
}
