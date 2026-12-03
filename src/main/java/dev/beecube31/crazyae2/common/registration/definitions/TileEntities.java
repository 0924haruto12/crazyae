package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelAdvanced;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelBasic;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelImproved;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelPerfect;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.fml.RegistryObject;

public final class TileEntities {
    public static final RegistryObject<TileEntityType<TileEnergyPanelBasic>> BASIC_SOLAR_PANEL =
            CrazyAE.TILE_ENTITIES.register("basic_solar_panel",
                    () -> TileEntityType.Builder.of(TileEnergyPanelBasic::new,
                            Blocks.BASIC_SOLAR_PANEL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEnergyPanelImproved>> IMPROVED_SOLAR_PANEL =
            CrazyAE.TILE_ENTITIES.register("improved_solar_panel",
                    () -> TileEntityType.Builder.of(TileEnergyPanelImproved::new,
                            Blocks.IMPROVED_SOLAR_PANEL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEnergyPanelAdvanced>> ADVANCED_SOLAR_PANEL =
            CrazyAE.TILE_ENTITIES.register("advanced_solar_panel",
                    () -> TileEntityType.Builder.of(TileEnergyPanelAdvanced::new,
                            Blocks.ADVANCED_SOLAR_PANEL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileEnergyPanelPerfect>> PERFECT_SOLAR_PANEL =
            CrazyAE.TILE_ENTITIES.register("perfect_solar_panel",
                    () -> TileEntityType.Builder.of(TileEnergyPanelPerfect::new,
                            Blocks.PERFECT_SOLAR_PANEL.get()).build(null));

    private TileEntities() {
    }

    public static void init() {
    }
}
