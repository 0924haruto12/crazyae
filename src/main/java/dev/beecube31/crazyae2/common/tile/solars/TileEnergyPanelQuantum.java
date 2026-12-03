package dev.beecube31.crazyae2.common.tile.solars;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileEnergyPanelQuantum extends TileEnergyPanelBase {
    public TileEnergyPanelQuantum() {
        super(TileEntities.QUANTUM_SOLAR_PANEL.get());
    }

    @Override
    protected double getPowerPerTick() {
        return CrazyAEConfig.quantumSolarPanelGenPerTick;
    }

    @Override
    protected double getPowerPerTickAtNight() {
        return CrazyAEConfig.quantumSolarPanelGenPerTickNight;
    }

    @Override
    protected double getCapacity() {
        return CrazyAEConfig.quantumSolarPanelCapacity;
    }
}
