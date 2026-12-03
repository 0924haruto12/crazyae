package dev.beecube31.crazyae2.common.tile.solars;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileEnergyPanelPerfect extends TileEnergyPanelBase {
    public TileEnergyPanelPerfect() {
        super(TileEntities.PERFECT_SOLAR_PANEL.get());
    }

    @Override
    protected double getPowerPerTick() {
        return CrazyAEConfig.perfectSolarPanelGenPerTick;
    }

    @Override
    protected double getPowerPerTickAtNight() {
        return CrazyAEConfig.perfectSolarPanelGenPerTickNight;
    }

    @Override
    protected double getCapacity() {
        return CrazyAEConfig.perfectSolarPanelCapacity;
    }
}
