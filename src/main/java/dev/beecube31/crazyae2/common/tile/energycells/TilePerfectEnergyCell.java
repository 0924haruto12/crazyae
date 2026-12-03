package dev.beecube31.crazyae2.common.tile.energycells;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TilePerfectEnergyCell extends TileBigEnergyCells {
    public TilePerfectEnergyCell() {
        super(TileEntities.PERFECT_ENERGY_CELL.get(), CrazyAEConfig.perEnergyCellCap);
    }
}
