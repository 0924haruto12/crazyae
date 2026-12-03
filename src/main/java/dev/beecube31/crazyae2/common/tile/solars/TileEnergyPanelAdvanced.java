package dev.beecube31.crazyae2.common.tile.solars;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileEnergyPanelAdvanced extends TileEnergyPanelBase {
    public TileEnergyPanelAdvanced() {
        super(TileEntities.ADVANCED_SOLAR_PANEL.get());
    }

    @Override
    protected double getPowerPerTick() {
        return CrazyAEConfig.advancedSolarPanelGenPerTick;
    }

    @Override
    protected double getPowerPerTickAtNight() {
        return CrazyAEConfig.advancedSolarPanelGenPerTickNight;
    }

    @Override
    protected double getCapacity() {
        return CrazyAEConfig.advancedSolarPanelCapacity;
    }
}
