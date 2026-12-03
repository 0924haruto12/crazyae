package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.blocks.BlockFluixilized;
import dev.beecube31.crazyae2.common.blocks.energycells.BlockDenseEnergyCell;
import dev.beecube31.crazyae2.common.blocks.grindstone.BlockImprovedCrank;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelAdvanced;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelBasic;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelImproved;
import dev.beecube31.crazyae2.common.blocks.solars.BlockPanelPerfect;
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
