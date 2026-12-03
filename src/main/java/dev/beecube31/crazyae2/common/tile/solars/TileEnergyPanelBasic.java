package dev.beecube31.crazyae2.common.tile.solars;

import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;

public class TileEnergyPanelBasic extends TileEnergyPanelBase {
    public TileEnergyPanelBasic() {
        super(TileEntities.BASIC_SOLAR_PANEL.get());
    }

    @Override
    protected double getPowerPerTick() {
        return CrazyAEConfig.basicSolarPanelGenPerTick;
    }

    @Override
    protected double getPowerPerTickAtNight() {
        return CrazyAEConfig.basicSolarPanelGenPerTickNight;
    }

    @Override
    protected double getCapacity() {
        return CrazyAEConfig.basicSolarPanelCapacity;
    }
}
