package dev.beecube31.crazyae2.common.tile.energycells;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.energy.IAEPowerStorage;
import appeng.api.networking.events.MENetworkPowerStorage;
import appeng.api.util.AECableType;
import appeng.api.util.AEPartLocation;
import appeng.block.networking.EnergyCellBlock;
import appeng.me.GridAccessException;
import appeng.tile.grid.AENetworkTileEntity;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.math.MathHelper;

import javax.annotation.Nonnull;

public class TileBigEnergyCells extends AENetworkTileEntity implements IAEPowerStorage {
    private double internalCurrentPower;
    private final double internalMaxPower;
    private byte currentMeta = -1;

    public TileBigEnergyCells(TileEntityType<?> type, double maxPower) {
        super(type);
        this.internalMaxPower = maxPower;
        this.getProxy().setIdlePowerUsage(0);
    }

    @Nonnull
    @Override
    public AECableType getCableConnectionType(@Nonnull AEPartLocation dir) {
        return AECableType.COVERED;
    }

    @Override
    public void onReady() {
        super.onReady();
        final int value = this.level.getBlockState(this.worldPosition).getValue(EnergyCellBlock.ENERGY_STORAGE);
        this.currentMeta = (byte) value;
        this.changePowerLevel();
    }

    public static int getStorageLevelFromFillFactor(double fillFactor) {
        final int factor = (int) (8.0 * fillFactor);
        return MathHelper.clamp(factor, 0, 4);
    }

    private void changePowerLevel() {
        if (this.hasLevel() && !this.isRemoved()) {
            final int storageLevel = getStorageLevelFromFillFactor(this.internalCurrentPower / this.internalMaxPower);
            if (this.currentMeta != storageLevel) {
                this.currentMeta = (byte) storageLevel;
                this.level.setBlockAndUpdate(this.worldPosition,
                        this.level.getBlockState(this.worldPosition)
                                .setValue(EnergyCellBlock.ENERGY_STORAGE, storageLevel));
            }
        }
    }

    @Override
    public void load(BlockState state, CompoundNBT data) {
        super.load(state, data);
        this.internalCurrentPower = data.getDouble("internalCurrentPower");
    }

    @Override
    public CompoundNBT save(CompoundNBT data) {
        super.save(data);
        data.putDouble("internalCurrentPower", this.internalCurrentPower);
        return data;
    }

    @Override
    public double injectAEPower(double amount, @Nonnull Actionable mode) {
        if (mode == Actionable.SIMULATE) {
            final double fakeBattery = this.internalCurrentPower + amount;
            return fakeBattery > this.internalMaxPower ? fakeBattery - this.internalMaxPower : 0;
        }

        if (this.internalCurrentPower < 0.01 && amount > 0.01) {
            this.getProxy().getNode().getGrid().postEvent(
                    new MENetworkPowerStorage(this, MENetworkPowerStorage.PowerEventType.PROVIDE_POWER));
        }

        this.internalCurrentPower += amount;
        if (this.internalCurrentPower > this.internalMaxPower) {
            amount = this.internalCurrentPower - this.internalMaxPower;
            this.internalCurrentPower = this.internalMaxPower;
            this.changePowerLevel();
            return amount;
        }

        this.changePowerLevel();
        return 0;
    }

    @Override
    public double getAEMaxPower() {
        return this.internalMaxPower;
    }

    @Override
    public double getAECurrentPower() {
        return this.internalCurrentPower;
    }

    @Override
    public boolean isAEPublicPowerStorage() {
        return true;
    }

    @Nonnull
    @Override
    public AccessRestriction getPowerFlow() {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double extractAEPower(double amount, @Nonnull Actionable mode, @Nonnull PowerMultiplier multiplier) {
        return multiplier.divide(this.extractAEPower(multiplier.multiply(amount), mode));
    }

    public double extractAEPower(double amount, @Nonnull Actionable mode) {
        if (mode == Actionable.SIMULATE) {
            return Math.min(this.internalCurrentPower, amount);
        }

        final boolean wasFull = this.internalCurrentPower >= this.internalMaxPower - 0.001;
        if (wasFull && amount > 0.001) {
            try {
                this.getProxy().getGrid().postEvent(new MENetworkPowerStorage(
                        this, MENetworkPowerStorage.PowerEventType.REQUEST_POWER));
            } catch (GridAccessException ignored) {
            }
        }

        if (this.internalCurrentPower > amount) {
            this.internalCurrentPower -= amount;
            this.changePowerLevel();
            return amount;
        }

        amount = this.internalCurrentPower;
        this.internalCurrentPower = 0;
        this.changePowerLevel();
        return amount;
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
