package dev.beecube31.crazyae2.common.tile.grindstone;

import appeng.api.implementations.tiles.ICrankable;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.common.tile.base.CrazyAEOCTile;
import net.minecraft.tileentity.ITickableTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;

public class TileImprovedCrank extends CrazyAEOCTile implements ITickableTileEntity {
    private final int ticksPerRotation = 15;
    private int rotation;
    private int hits;

    public TileImprovedCrank() {
        super(TileEntities.IMPROVED_CRANK.get());
    }

    @Override
    public void tick() {
        if (this.rotation > 0) {
            this.rotation--;
            final ICrankable grinder = this.getGrinder();
            if (grinder != null) {
                grinder.applyTurn();
            }
        }
    }

    private ICrankable getGrinder() {
        if (this.level == null || this.level.isClientSide()) {
            return null;
        }

        final Direction grinder = this.getUp().getOpposite();
        final TileEntity tile = this.level.getBlockEntity(this.worldPosition.relative(grinder));
        return tile instanceof ICrankable ? (ICrankable) tile : null;
    }

    public boolean power() {
        if (this.level == null || this.level.isClientSide()) {
            return false;
        }

        if (this.rotation <= 0) {
            final ICrankable grinder = this.getGrinder();
            if (grinder != null) {
                if (grinder.canTurn()) {
                    this.rotation += this.ticksPerRotation;
                    return true;
                }

                if (++this.hits > 20) {
                    this.level.destroyBlock(this.worldPosition, false);
                }
            }
        }

        return false;
    }
}
