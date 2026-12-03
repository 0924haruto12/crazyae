package dev.beecube31.crazyae2.common.tile.energycells;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileAdvancedEnergyCell extends TileBigEnergyCells {
    public TileAdvancedEnergyCell() {
        super(TileEntities.ADVANCED_ENERGY_CELL.get(), CrazyAEConfig.advEnergyCellCap);
    }
}
