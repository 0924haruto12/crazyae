package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.common.items.cells.storage.DenseFluidCell;
import dev.beecube31.crazyae2.common.items.cells.storage.DenseItemCell;
import dev.beecube31.crazyae2.common.items.cells.storage.CrazyFluidCell;
import dev.beecube31.crazyae2.common.items.cells.storage.CrazyItemCell;
import dev.beecube31.crazyae2.common.items.cells.portable.CrazyPortableCellItem;
import dev.beecube31.crazyae2.common.items.materials.CrazyMaterialItem;
import dev.beecube31.crazyae2.common.items.materials.StorageComponentItem;
import dev.beecube31.crazyae2.common.items.tools.ToolColorizer;
import dev.beecube31.crazyae2.common.items.upgrades.CrazyAEUpgradeModule;
import dev.beecube31.crazyae2.common.parts.PartImprovedExportBus;
import dev.beecube31.crazyae2.common.parts.PartImprovedImportBus;
import dev.beecube31.crazyae2.common.parts.PartPatternsInterface;
import dev.beecube31.crazyae2.common.parts.PartPerfectInterface;
import dev.beecube31.crazyae2.common.parts.PartThroughputConversionMonitor;
import dev.beecube31.crazyae2.common.parts.PartThroughputStorageMonitor;
import appeng.items.parts.PartItem;
import net.minecraft.item.Item;
import net.minecraftforge.fml.RegistryObject;

public final class Items {
    private static final int ITEM_TYPES = 63;
    private static final int FLUID_TYPES = 15;

    // Storage components. Master registers components up to 128GB; only the
    // first eight tiers are used by the dense cells below.
    public static final RegistryObject<Item> CELL_PART_256K = component("cell_part_256k", 256L * 1024);
    public static final RegistryObject<Item> CELL_PART_1MB = component("cell_part_1mb", 1024L * 1024);
    public static final RegistryObject<Item> CELL_PART_4MB = component("cell_part_4mb", 4096L * 1024);
    public static final RegistryObject<Item> CELL_PART_16MB = component("cell_part_16mb", 16384L * 1024);
    public static final RegistryObject<Item> CELL_PART_64MB = component("cell_part_64mb", 65536L * 1024);
    public static final RegistryObject<Item> CELL_PART_256MB = component("cell_part_256mb", 262144L * 1024);
    public static final RegistryObject<Item> CELL_PART_1GB = component("cell_part_1gb", 1048576L * 1024);
    public static final RegistryObject<Item> CELL_PART_2GB = component("cell_part_2gb", 2097152L * 1024);
    public static final RegistryObject<Item> CELL_PART_8GB = component("cell_part_8gb", 8388608L * 1024);
    public static final RegistryObject<Item> CELL_PART_32GB = component("cell_part_32gb", 33554432L * 1024);
    public static final RegistryObject<Item> CELL_PART_128GB = component("cell_part_128gb", 134217728L * 1024);

    public static final RegistryObject<Item> CELL_PART_FLUID_256K = component("cell_part_fluid_256k", 256L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_1MB = component("cell_part_fluid_1mb", 1024L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_4MB = component("cell_part_fluid_4mb", 4096L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_16MB = component("cell_part_fluid_16mb", 16384L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_64MB = component("cell_part_fluid_64mb", 65536L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_256MB = component("cell_part_fluid_256mb", 262144L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_1GB = component("cell_part_fluid_1gb", 1048576L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_2GB = component("cell_part_fluid_2gb", 2097152L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_8GB = component("cell_part_fluid_8gb", 8388608L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_32GB = component("cell_part_fluid_32gb", 33554432L * 1024);
    public static final RegistryObject<Item> CELL_PART_FLUID_128GB = component("cell_part_fluid_128gb", 134217728L * 1024);

    public static final RegistryObject<Item> STORAGE_CELL_256K = itemCell("storage_cell_256k", 256 * 1024, 4);
    public static final RegistryObject<Item> STORAGE_CELL_1MB = itemCell("storage_cell_1mb", 1024 * 1024, 6);
    public static final RegistryObject<Item> STORAGE_CELL_4MB = itemCell("storage_cell_4mb", 4096 * 1024, 8);
    public static final RegistryObject<Item> STORAGE_CELL_16MB = itemCell("storage_cell_16mb", 16384 * 1024, 12);
    public static final RegistryObject<Item> STORAGE_CELL_64MB = itemCell("storage_cell_64mb", 65536 * 1024, 24);
    public static final RegistryObject<Item> STORAGE_CELL_256MB = itemCell("storage_cell_256mb", 262144 * 1024, 40);
    public static final RegistryObject<Item> STORAGE_CELL_1GB = itemCell("storage_cell_1gb", 1048576 * 1024, 52);
    public static final RegistryObject<Item> STORAGE_CELL_2GB = itemCell("storage_cell_2gb", Integer.MAX_VALUE, 64);

    // Long (64-bit) item cells. These do not implement IStorageCell, so AE2's
    // BasicCellHandler leaves them alone and CrazyCellHandler owns them.
    public static final RegistryObject<Item> STORAGE_CELL_8GB = longItemCell("storage_cell_8gb", 8589934592L, 48);
    public static final RegistryObject<Item> STORAGE_CELL_32GB = longItemCell("storage_cell_32gb", 34359738368L, 64);
    public static final RegistryObject<Item> STORAGE_CELL_128GB =
            longItemCell("storage_cell_128gb", 137438953472L, 96);

    public static final RegistryObject<Item> FLUID_STORAGE_CELL_256K = fluidCell("fluid_storage_cell_256k", 256 * 1024, 4);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_1MB = fluidCell("fluid_storage_cell_1mb", 1024 * 1024, 6);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_4MB = fluidCell("fluid_storage_cell_4mb", 4096 * 1024, 8);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_16MB = fluidCell("fluid_storage_cell_16mb", 16384 * 1024, 12);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_64MB = fluidCell("fluid_storage_cell_64mb", 65536 * 1024, 24);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_256MB = fluidCell("fluid_storage_cell_256mb", 262144 * 1024, 40);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_1GB = fluidCell("fluid_storage_cell_1gb", 1048576 * 1024, 52);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_2GB = fluidCell("fluid_storage_cell_2gb", Integer.MAX_VALUE, 64);

    public static final RegistryObject<Item> FLUID_STORAGE_CELL_8GB =
            longFluidCell("fluid_storage_cell_8gb", 8589934592L, 48);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_32GB =
            longFluidCell("fluid_storage_cell_32gb", 34359738368L, 64);
    public static final RegistryObject<Item> FLUID_STORAGE_CELL_128GB =
            longFluidCell("fluid_storage_cell_128gb", 137438953472L, 96);

    // Portable cells. 1MB..2GB were previously missing entirely in 1.16.5;
    // all ten tiers now share the long inventory.
    public static final RegistryObject<Item> PORTABLE_CELL_1MB = portableCell("portable_cell_1mb", 1L << 20);
    public static final RegistryObject<Item> PORTABLE_CELL_4MB = portableCell("portable_cell_4mb", 4L << 20);
    public static final RegistryObject<Item> PORTABLE_CELL_16MB = portableCell("portable_cell_16mb", 16L << 20);
    public static final RegistryObject<Item> PORTABLE_CELL_64MB = portableCell("portable_cell_64mb", 64L << 20);
    public static final RegistryObject<Item> PORTABLE_CELL_256MB = portableCell("portable_cell_256mb", 256L << 20);
    public static final RegistryObject<Item> PORTABLE_CELL_1GB = portableCell("portable_cell_1gb", 1L << 30);
    public static final RegistryObject<Item> PORTABLE_CELL_2GB = portableCell("portable_cell_2gb", 2L << 30);
    public static final RegistryObject<Item> PORTABLE_CELL_8GB = portableCell("portable_cell_8gb", 8L << 30);
    public static final RegistryObject<Item> PORTABLE_CELL_32GB = portableCell("portable_cell_32gb", 32L << 30);
    public static final RegistryObject<Item> PORTABLE_CELL_128GB = portableCell("portable_cell_128gb", 128L << 30);

    // Materials
    public static final RegistryObject<Item> FLUIXILIZED_CRYSTAL =
            item("fluixilized_crystal", () -> new CrazyMaterialItem(new Item.Properties().tab(CrazyAE.CREATIVE_TAB)));
    public static final RegistryObject<Item> QUANTUM_PROCESSOR =
            item("quantum_processor", () -> new CrazyMaterialItem(new Item.Properties().tab(CrazyAE.CREATIVE_TAB)));

    // Upgrade cards
    public static final RegistryObject<Item> IMPROVED_SPEED_CARD =
            item("improved_speed_card", () -> new CrazyAEUpgradeModule(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), CrazyUpgradeType.IMPROVED_SPEED));
    public static final RegistryObject<Item> ADVANCED_SPEED_CARD =
            item("advanced_speed_card", () -> new CrazyAEUpgradeModule(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), CrazyUpgradeType.ADVANCED_SPEED));
    public static final RegistryObject<Item> STACKS_CARD =
            item("stacks_card", () -> new CrazyAEUpgradeModule(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), CrazyUpgradeType.STACKS));

    // Tools
    public static final RegistryObject<Item> COLORIZER =
            item("colorizer", () -> new ToolColorizer(new Item.Properties()
                    .stacksTo(1)
                    .tab(CrazyAE.CREATIVE_TAB)));

    // Cable parts
    public static final RegistryObject<Item> CABLE_PERFECT_INTERFACE =
            item("cable_perfect_interface", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartPerfectInterface::new));
    public static final RegistryObject<Item> CABLE_PATTERNS_INTERFACE =
            item("cable_patterns_interface", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartPatternsInterface::new));
    public static final RegistryObject<Item> IMPROVED_IMPORT_BUS =
            item("improved_import_bus", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartImprovedImportBus::new));
    public static final RegistryObject<Item> IMPROVED_EXPORT_BUS =
            item("improved_export_bus", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartImprovedExportBus::new));
    public static final RegistryObject<Item> THROUGHPUT_STORAGE_MONITOR =
            item("throughput_storage_monitor", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartThroughputStorageMonitor::new));
    public static final RegistryObject<Item> THROUGHPUT_CONVERSION_MONITOR =
            item("throughput_conversion_monitor", () -> new PartItem<>(
                    new Item.Properties().tab(CrazyAE.CREATIVE_TAB), PartThroughputConversionMonitor::new));

    private Items() {
    }

    /** Forces static initialization of this class. */
    public static void init() {
    }

    private static RegistryObject<Item> component(String name, long bytes) {
        return CrazyAE.ITEMS.register(name,
                () -> new StorageComponentItem(new Item.Properties().tab(CrazyAE.CREATIVE_TAB), bytes));
    }

    private static RegistryObject<Item> item(String name, java.util.function.Supplier<Item> supplier) {
        return CrazyAE.ITEMS.register(name, supplier);
    }

    private static RegistryObject<Item> itemCell(String name, int bytes, double idleDrain) {
        return CrazyAE.ITEMS.register(name,
                () -> new DenseItemCell(new Item.Properties().tab(CrazyAE.CREATIVE_TAB),
                        bytes, 1, ITEM_TYPES, idleDrain));
    }

    private static RegistryObject<Item> fluidCell(String name, int bytes, double idleDrain) {
        return CrazyAE.ITEMS.register(name,
                () -> new DenseFluidCell(new Item.Properties().tab(CrazyAE.CREATIVE_TAB),
                        bytes, 1, FLUID_TYPES, idleDrain));
    }

    private static RegistryObject<Item> longItemCell(String name, long bytes, double idleDrain) {
        return CrazyAE.ITEMS.register(name,
                () -> new CrazyItemCell(new Item.Properties().tab(CrazyAE.CREATIVE_TAB),
                        bytes, 1L, ITEM_TYPES, idleDrain));
    }

    private static RegistryObject<Item> longFluidCell(String name, long bytes, double idleDrain) {
        return CrazyAE.ITEMS.register(name,
                () -> new CrazyFluidCell(new Item.Properties().tab(CrazyAE.CREATIVE_TAB),
                        bytes, 1L, FLUID_TYPES, idleDrain));
    }

    private static RegistryObject<Item> portableCell(String name, long totalBytes) {
        return CrazyAE.ITEMS.register(name,
                () -> new CrazyPortableCellItem(totalBytes, ITEM_TYPES,
                        new Item.Properties().tab(CrazyAE.CREATIVE_TAB)));
    }
}
