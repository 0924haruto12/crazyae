package dev.beecube31.crazyae2.common.blocks.energycells;

import appeng.block.networking.EnergyCellBlock;

public class BlockDenseEnergyCell extends EnergyCellBlock {
    private final double maxPower;

    public BlockDenseEnergyCell(double maxPower) {
        this.maxPower = maxPower;
    }

    @Override
    public double getMaxPower() {
        return this.maxPower;
    }
}
