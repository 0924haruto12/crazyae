package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.tile.energycells.TileAdvancedEnergyCell;
import dev.beecube31.crazyae2.common.tile.energycells.TileImprovedEnergyCell;
import dev.beecube31.crazyae2.common.tile.energycells.TilePerfectEnergyCell;
import dev.beecube31.crazyae2.common.tile.energycells.TileQuantumEnergyCell;
import dev.beecube31.crazyae2.common.tile.crafting.TileCrazyCraftingAccelerator;
import dev.beecube31.crazyae2.common.tile.crafting.TileCrazyCraftingStorage;
import dev.beecube31.crazyae2.common.tile.crafting.TileImprovedMAC;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import dev.beecube31.crazyae2.common.tile.grindstone.TileImprovedCrank;
import dev.beecube31.crazyae2.common.tile.misc.TileImprovedCondenser;
import dev.beecube31.crazyae2.common.tile.networking.TileBigCrystalCharger;
import dev.beecube31.crazyae2.common.tile.networking.TileCraftingUnitsCombiner;
import dev.beecube31.crazyae2.common.tile.networking.TileImprovedIOPort;
import dev.beecube31.crazyae2.common.tile.networking.TilePatternsInterface;
import dev.beecube31.crazyae2.common.tile.networking.TilePerfectInterface;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelAdvanced;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelBasic;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelImproved;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelPerfect;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelQuantum;
import dev.beecube31.crazyae2.common.tile.storage.TileImprovedDrive;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanEnergy;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanFluids;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanItems;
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

    public static final RegistryObject<TileEntityType<TileEnergyPanelQuantum>> QUANTUM_SOLAR_PANEL =
            CrazyAE.TILE_ENTITIES.register("quantum_solar_panel",
                    () -> TileEntityType.Builder.of(TileEnergyPanelQuantum::new,
                            Blocks.QUANTUM_SOLAR_PANEL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileTrashcanItems>> TRASHCAN_ITEMS =
            CrazyAE.TILE_ENTITIES.register("trashcan_items",
                    () -> TileEntityType.Builder.of(TileTrashcanItems::new,
                            Blocks.TRASHCAN_ITEMS.get()).build(null));

    public static final RegistryObject<TileEntityType<TileTrashcanFluids>> TRASHCAN_FLUIDS =
            CrazyAE.TILE_ENTITIES.register("trashcan_fluids",
                    () -> TileEntityType.Builder.of(TileTrashcanFluids::new,
                            Blocks.TRASHCAN_FLUIDS.get()).build(null));

    public static final RegistryObject<TileEntityType<TileTrashcanEnergy>> TRASHCAN_ENERGY =
            CrazyAE.TILE_ENTITIES.register("trashcan_energy",
                    () -> TileEntityType.Builder.of(TileTrashcanEnergy::new,
                            Blocks.TRASHCAN_ENERGY.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedEnergyCell>> IMPROVED_ENERGY_CELL =
            CrazyAE.TILE_ENTITIES.register("improved_energy_cell",
                    () -> TileEntityType.Builder.of(TileImprovedEnergyCell::new,
                            Blocks.IMPROVED_ENERGY_CELL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileAdvancedEnergyCell>> ADVANCED_ENERGY_CELL =
            CrazyAE.TILE_ENTITIES.register("advanced_energy_cell",
                    () -> TileEntityType.Builder.of(TileAdvancedEnergyCell::new,
                            Blocks.ADVANCED_ENERGY_CELL.get()).build(null));

    public static final RegistryObject<TileEntityType<TilePerfectEnergyCell>> PERFECT_ENERGY_CELL =
            CrazyAE.TILE_ENTITIES.register("perfect_energy_cell",
                    () -> TileEntityType.Builder.of(TilePerfectEnergyCell::new,
                            Blocks.PERFECT_ENERGY_CELL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileQuantumEnergyCell>> QUANTUM_ENERGY_CELL =
            CrazyAE.TILE_ENTITIES.register("quantum_energy_cell",
                    () -> TileEntityType.Builder.of(TileQuantumEnergyCell::new,
                            Blocks.QUANTUM_ENERGY_CELL.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedCrank>> IMPROVED_CRANK =
            CrazyAE.TILE_ENTITIES.register("improved_crank",
                    () -> TileEntityType.Builder.of(TileImprovedCrank::new,
                            Blocks.IMPROVED_CRANK.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedDrive>> IMPROVED_DRIVE =
            CrazyAE.TILE_ENTITIES.register("improved_drive",
                    () -> TileEntityType.Builder.of(TileImprovedDrive::new,
                            Blocks.IMPROVED_DRIVE.get()).build(null));

    public static final RegistryObject<TileEntityType<TileBigCrystalCharger>> IMPROVED_CRYSTAL_CHARGER =
            CrazyAE.TILE_ENTITIES.register("improved_crystal_charger",
                    () -> TileEntityType.Builder.of(TileBigCrystalCharger::new,
                            Blocks.IMPROVED_CRYSTAL_CHARGER.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedIOPort>> IMPROVED_IO_PORT =
            CrazyAE.TILE_ENTITIES.register("improved_io_port",
                    () -> TileEntityType.Builder.of(TileImprovedIOPort::new,
                            Blocks.IMPROVED_IO_PORT.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedCondenser>> IMPROVED_CONDENSER =
            CrazyAE.TILE_ENTITIES.register("improved_condenser",
                    () -> TileEntityType.Builder.of(TileImprovedCondenser::new,
                            Blocks.IMPROVED_CONDENSER.get()).build(null));

    public static final RegistryObject<TileEntityType<TileImprovedMAC>> IMPROVED_MAC =
            CrazyAE.TILE_ENTITIES.register("improved_mac",
                    () -> TileEntityType.Builder.of(TileImprovedMAC::new,
                            Blocks.IMPROVED_MAC.get()).build(null));

    public static final RegistryObject<TileEntityType<TilePerfectInterface>> PERFECT_INTERFACE =
            CrazyAE.TILE_ENTITIES.register("perfect_interface",
                    () -> TileEntityType.Builder.of(TilePerfectInterface::new,
                            Blocks.PERFECT_INTERFACE.get()).build(null));

    public static final RegistryObject<TileEntityType<TilePatternsInterface>> PATTERNS_INTERFACE =
            CrazyAE.TILE_ENTITIES.register("patterns_interface",
                    () -> TileEntityType.Builder.of(TilePatternsInterface::new,
                            Blocks.PATTERNS_INTERFACE.get()).build(null));

    // ------------------------------------------------------------------
    // Milestone 4: crafting units. One tile type per category keeps the
    // registration small; the concrete unit type is read from the block.
    // ------------------------------------------------------------------

    public static final RegistryObject<TileEntityType<TileCrazyCraftingStorage>> CRAZY_CRAFTING_STORAGE =
            CrazyAE.TILE_ENTITIES.register("crazy_crafting_storage",
                    () -> TileEntityType.Builder.of(TileCrazyCraftingStorage::new,
                            Blocks.CRAFTING_STORAGE_1MB.get(),
                            Blocks.CRAFTING_STORAGE_4MB.get(),
                            Blocks.CRAFTING_STORAGE_16MB.get(),
                            Blocks.CRAFTING_STORAGE_64MB.get(),
                            Blocks.CRAFTING_STORAGE_256MB.get(),
                            Blocks.CRAFTING_STORAGE_1GB.get(),
                            Blocks.CRAFTING_STORAGE_2GB.get(),
                            Blocks.CRAFTING_STORAGE_8GB.get(),
                            Blocks.CRAFTING_STORAGE_32GB.get(),
                            Blocks.CRAFTING_STORAGE_128GB.get(),
                            Blocks.CRAFTING_STORAGE_CREATIVE.get()).build(null));

    public static final RegistryObject<TileEntityType<TileCrazyCraftingAccelerator>> CRAZY_CRAFTING_ACCELERATOR =
            CrazyAE.TILE_ENTITIES.register("crazy_crafting_accelerator",
                    () -> TileEntityType.Builder.of(TileCrazyCraftingAccelerator::new,
                            Blocks.CRAFTING_ACCELERATOR_4X.get(),
                            Blocks.CRAFTING_ACCELERATOR_16X.get(),
                            Blocks.CRAFTING_ACCELERATOR_64X.get(),
                            Blocks.CRAFTING_ACCELERATOR_256X.get(),
                            Blocks.CRAFTING_ACCELERATOR_1024X.get(),
                            Blocks.CRAFTING_ACCELERATOR_4096X.get(),
                            Blocks.CRAFTING_ACCELERATOR_16384X.get(),
                            Blocks.CRAFTING_ACCELERATOR_65536X.get(),
                            Blocks.CRAFTING_ACCELERATOR_262144X.get(),
                            Blocks.CRAFTING_ACCELERATOR_1048576X.get(),
                            Blocks.CRAFTING_ACCELERATOR_4194304X.get(),
                            Blocks.CRAFTING_ACCELERATOR_CREATIVE.get()).build(null));

    public static final RegistryObject<TileEntityType<TileCraftingUnitsCombiner>> CRAFTING_UNITS_COMBINER =
            CrazyAE.TILE_ENTITIES.register("crafting_units_combiner",
                    () -> TileEntityType.Builder.of(TileCraftingUnitsCombiner::new,
                            Blocks.CRAFTING_UNITS_COMBINER.get()).build(null));

    public static final RegistryObject<TileEntityType<TileQuantumCPU>> QUANTUM_CPU =
            CrazyAE.TILE_ENTITIES.register("quantum_cpu",
                    () -> TileEntityType.Builder.of(TileQuantumCPU::new,
                            Blocks.QUANTUM_CPU.get()).build(null));

    private TileEntities() {
    }

    public static void init() {
    }
}
