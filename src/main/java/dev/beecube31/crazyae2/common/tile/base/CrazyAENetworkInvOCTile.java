package dev.beecube31.crazyae2.common.tile.base;

import appeng.tile.grid.AENetworkInvTileEntity;
import dev.beecube31.crazyae2.common.interfaces.IOperationsCounterTile;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntityType;

public abstract class CrazyAENetworkInvOCTile extends AENetworkInvTileEntity implements IOperationsCounterTile {
    protected double completedOperations;

    protected CrazyAENetworkInvOCTile(TileEntityType<?> type) {
        super(type);
    }

    @Override
    public CompoundNBT save(CompoundNBT data) {
        super.save(data);
        data.putDouble("completedOperations", this.completedOperations);
        return data;
    }

    @Override
    public void load(BlockState state, CompoundNBT data) {
        super.load(state, data);
        this.completedOperations = data.getDouble("completedOperations");
    }

    @Override
    public double getCompletedOperations() {
        return this.completedOperations;
    }

    @Override
    public void addCompletedOperations() {
        this.completedOperations++;
    }

    @Override
    public void addCompletedOperations(double amount) {
        this.completedOperations += amount;
    }
}
