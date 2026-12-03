package dev.beecube31.crazyae2.common.tile.energycells;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileQuantumEnergyCell extends TileBigEnergyCells {
    public TileQuantumEnergyCell() {
        super(TileEntities.QUANTUM_ENERGY_CELL.get(), CrazyAEConfig.quantumEnergyCellCap);
    }
}
