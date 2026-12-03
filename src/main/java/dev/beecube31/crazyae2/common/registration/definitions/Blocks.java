package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.blocks.BlockFluixilized;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingAccelerator;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCrazyCraftingStorage;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockCraftingUnitsCombiner;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockImprovedMAC;
import dev.beecube31.crazyae2.common.blocks.crafting.BlockQuantumCPU;
import dev.beecube31.crazyae2.common.blocks.energycells.BlockDenseEnergyCell;
import dev.beecube31.crazyae2.common.blocks.grindstone.BlockImprovedCrank;
import dev.beecube31.crazyae2.common.blocks.misc.BlockImprovedCondenser;
import dev.beecube31.crazyae2.common.blocks.networking.BlockImprovedCrystalCharger;
import dev.beecube31.crazyae2.common.blocks.networking.BlockImprovedIOPort;
import dev.beecube31.crazyae2.common.blocks.networking.BlockPatternsInterface;
import dev.beecube31.crazyae2.common.blocks.networking.BlockPerfectInterface;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelAdvanced;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelBasic;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelImproved;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelPerfect;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelQuantum;
import dev.beecube31.crazyae2.common.blocks.storage.BlockImprovedDrive;
import dev.beecube31.crazyae2.common.blocks.trashcans.BlockTrashcan;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.enums.crafting.CrazyAECraftingUnitType;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;

import java.util.function.Supplier;

public final class Blocks {
    public static final RegistryObject<Block> BASIC_SOLAR_PANEL =
            block("basic_solar_panel", BlockPanelBasic::new);
    public static final RegistryObject<Block> IMPROVED_SOLAR_PANEL =
            block("improved_solar_panel", BlockPanelImproved::new);
    public static final RegistryObject<Block> ADVANCED_SOLAR_PANEL =
            block("advanced_solar_panel", BlockPanelAdvanced::new);
    public static final RegistryObject<Block> PERFECT_SOLAR_PANEL =
            block("perfect_solar_panel", BlockPanelPerfect::new);
    public static final RegistryObject<Block> QUANTUM_SOLAR_PANEL =
            block("quantum_solar_panel", BlockPanelQuantum::new);

    public static final RegistryObject<Block> TRASHCAN_ITEMS =
            block("trashcan_items", () -> new BlockTrashcan(TrashcanType.ITEMS));
    public static final RegistryObject<Block> TRASHCAN_FLUIDS =
            block("trashcan_fluids", () -> new BlockTrashcan(TrashcanType.FLUIDS));
    public static final RegistryObject<Block> TRASHCAN_ENERGY =
            block("trashcan_energy", () -> new BlockTrashcan(TrashcanType.ENERGY));

    public static final RegistryObject<Block> IMPROVED_ENERGY_CELL =
            block("improved_energy_cell", () -> new BlockDenseEnergyCell(CrazyAEConfig.impEnergyCellCap));
    public static final RegistryObject<Block> ADVANCED_ENERGY_CELL =
            block("advanced_energy_cell", () -> new BlockDenseEnergyCell(CrazyAEConfig.advEnergyCellCap));
    public static final RegistryObject<Block> PERFECT_ENERGY_CELL =
            block("perfect_energy_cell", () -> new BlockDenseEnergyCell(CrazyAEConfig.perEnergyCellCap));
    public static final RegistryObject<Block> QUANTUM_ENERGY_CELL =
            block("quantum_energy_cell", () -> new BlockDenseEnergyCell(CrazyAEConfig.quantumEnergyCellCap));

    public static final RegistryObject<Block> FLUIXILIZED_BLOCK =
            block("fluixilized_block", BlockFluixilized::new);

    public static final RegistryObject<Block> IMPROVED_CRANK =
            block("improved_crank", BlockImprovedCrank::new);

    public static final RegistryObject<Block> IMPROVED_DRIVE =
            block("improved_drive", BlockImprovedDrive::new);
    public static final RegistryObject<Block> IMPROVED_CRYSTAL_CHARGER =
            block("improved_crystal_charger", BlockImprovedCrystalCharger::new);
    public static final RegistryObject<Block> IMPROVED_IO_PORT =
            block("improved_io_port", BlockImprovedIOPort::new);
    public static final RegistryObject<Block> IMPROVED_CONDENSER =
            block("improved_condenser", BlockImprovedCondenser::new);
    public static final RegistryObject<Block> IMPROVED_MAC =
            block("improved_mac", BlockImprovedMAC::new);
    public static final RegistryObject<Block> PERFECT_INTERFACE =
            block("perfect_interface", BlockPerfectInterface::new);
    public static final RegistryObject<Block> PATTERNS_INTERFACE =
            block("patterns_interface", BlockPatternsInterface::new);

    // ------------------------------------------------------------------
    // Milestone 4: crafting units
    // ------------------------------------------------------------------

    public static final RegistryObject<Block> CRAFTING_STORAGE_1MB =
            block("1mb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_1MB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_4MB =
            block("4mb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_4MB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_16MB =
            block("16mb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_16MB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_64MB =
            block("64mb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_64MB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_256MB =
            block("256mb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_256MB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_1GB =
            block("1gb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_1GB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_2GB =
            block("2gb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_2GB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_8GB =
            block("8gb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_8GB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_32GB =
            block("32gb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_32GB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_128GB =
            block("128gb_crafting_storage", () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_128GB));
    public static final RegistryObject<Block> CRAFTING_STORAGE_CREATIVE =
            block("creative_crafting_storage",
                    () -> new BlockCrazyCraftingStorage(CrazyAECraftingUnitType.STORAGE_CREATIVE));

    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_4X =
            block("4x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_4X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_16X =
            block("16x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_16X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_64X =
            block("64x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_64X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_256X =
            block("256x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_256X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_1024X =
            block("1024x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_1024X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_4096X =
            block("4096x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_4096X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_16384X =
            block("16384x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_16384X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_65536X =
            block("65536x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_65536X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_262144X =
            block("262144x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_262144X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_1048576X =
            block("1048576x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_1048576X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_4194304X =
            block("4194304x_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_4194304X));
    public static final RegistryObject<Block> CRAFTING_ACCELERATOR_CREATIVE =
            block("creative_crafting_accelerator",
                    () -> new BlockCrazyCraftingAccelerator(CrazyAECraftingUnitType.ACCELERATOR_CREATIVE));

    public static final RegistryObject<Block> CRAFTING_UNITS_COMBINER =
            block("crafting_units_combiner", BlockCraftingUnitsCombiner::new);

    public static final RegistryObject<Block> QUANTUM_CPU =
            block("quantum_cpu", BlockQuantumCPU::new);

    private Blocks() {
    }

    public static void init() {
    }

    private static RegistryObject<Block> block(String name, Supplier<Block> supplier) {
        final RegistryObject<Block> block = CrazyAE.BLOCKS.register(name, supplier);
        CrazyAE.ITEMS.register(name, () -> new BlockItem(block.get(),
                new Item.Properties().tab(CrazyAE.CREATIVE_TAB)));
        return block;
    }
}
