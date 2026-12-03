package dev.beecube31.crazyae2.common.tile.solars;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileEnergyPanelImproved extends TileEnergyPanelBase {
    public TileEnergyPanelImproved() {
        super(TileEntities.IMPROVED_SOLAR_PANEL.get());
    }

    @Override
    protected double getPowerPerTick() {
        return CrazyAEConfig.improvedSolarPanelGenPerTick;
    }

    @Override
    protected double getPowerPerTickAtNight() {
        return CrazyAEConfig.improvedSolarPanelGenPerTickNight;
    }

    @Override
    protected double getCapacity() {
        return CrazyAEConfig.improvedSolarPanelCapacity;
    }
}
