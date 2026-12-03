package dev.beecube31.crazyae2;

import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.Items;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import appeng.api.config.Upgrades;
import appeng.api.parts.IPartModels;
import appeng.core.Api;
import appeng.items.parts.PartModelsHelper;
import dev.beecube31.crazyae2.client.ClientSetup;
import dev.beecube31.crazyae2.common.networking.CrazyNetworkHandler;
import dev.beecube31.crazyae2.common.items.cells.inv.CrazyCellHandler;
import dev.beecube31.crazyae2.common.parts.PartImprovedExportBus;
import dev.beecube31.crazyae2.common.parts.PartImprovedImportBus;
import dev.beecube31.crazyae2.common.parts.PartPatternsInterface;
import dev.beecube31.crazyae2.common.parts.PartPerfectInterface;
import dev.beecube31.crazyae2.common.parts.PartThroughputConversionMonitor;
import dev.beecube31.crazyae2.common.parts.PartThroughputStorageMonitor;
import net.minecraft.block.Block;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Tags.MODID)
public class CrazyAE {
    public static final Logger LOGGER = LogManager.getLogger(Tags.MODNAME);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Tags.MODID);
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Tags.MODID);
    public static final DeferredRegister<TileEntityType<?>> TILE_ENTITIES =
            DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, Tags.MODID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, Tags.MODID);

    public static final ItemGroup CREATIVE_TAB = new ItemGroup(Tags.MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.STORAGE_CELL_1MB.get());
        }
    };

    public CrazyAE() {
        Blocks.init();
        TileEntities.init();
        Items.init();
        Containers.init();

        LOGGER.info("CrazyAE constructor: {} items, {} blocks, {} tile entities, {} containers queued",
                ITEMS.getEntries().size(), BLOCKS.getEntries().size(), TILE_ENTITIES.getEntries().size(),
                CONTAINERS.getEntries().size());

        final IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        TILE_ENTITIES.register(bus);
        CONTAINERS.register(bus);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientSetup::registerConfig);

        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CrazyNetworkHandler.register();
            Api.instance().registries().cell().addCellHandler(CrazyCellHandler.INSTANCE);
            this.registerUpgradeSupport();
            this.registerPartModels();
            LOGGER.info("CrazyAE 1.16.5 port loaded with {} registered items", ITEMS.getEntries().size());
        });
    }

    private void registerPartModels() {
        final IPartModels partModels = Api.instance().registries().partModels();
        partModels.registerModels(PartModelsHelper.createModels(PartImprovedImportBus.class));
        partModels.registerModels(PartModelsHelper.createModels(PartImprovedExportBus.class));
        partModels.registerModels(PartModelsHelper.createModels(PartPerfectInterface.class));
        partModels.registerModels(PartModelsHelper.createModels(PartPatternsInterface.class));
        partModels.registerModels(PartModelsHelper.createModels(PartThroughputStorageMonitor.class));
        partModels.registerModels(PartModelsHelper.createModels(PartThroughputConversionMonitor.class));
    }

    private void registerUpgradeSupport() {
        Upgrades.SPEED.registerItem(Blocks.TRASHCAN_ITEMS.get(), 4);
        Upgrades.SPEED.registerItem(Blocks.TRASHCAN_FLUIDS.get(), 4);
        Upgrades.SPEED.registerItem(Blocks.TRASHCAN_ENERGY.get(), 4);

        Upgrades.CAPACITY.registerItem(Blocks.TRASHCAN_ITEMS.get(), 4);
        Upgrades.CAPACITY.registerItem(Blocks.TRASHCAN_FLUIDS.get(), 4);
        Upgrades.CAPACITY.registerItem(Blocks.TRASHCAN_ENERGY.get(), 4);

        Upgrades.REDSTONE.registerItem(Blocks.TRASHCAN_ITEMS.get(), 2);
        Upgrades.REDSTONE.registerItem(Blocks.TRASHCAN_FLUIDS.get(), 2);
        Upgrades.REDSTONE.registerItem(Blocks.TRASHCAN_ENERGY.get(), 2);

        Upgrades.FUZZY.registerItem(Blocks.TRASHCAN_ITEMS.get(), 1);
        Upgrades.FUZZY.registerItem(Blocks.TRASHCAN_FLUIDS.get(), 1);

        Upgrades.SPEED.registerItem(Blocks.IMPROVED_IO_PORT.get(), 4);
        Upgrades.REDSTONE.registerItem(Blocks.IMPROVED_IO_PORT.get(), 1);

        Upgrades.SPEED.registerItem(Blocks.IMPROVED_CRYSTAL_CHARGER.get(), 4);

        // Milestone 3: improved MAC, interfaces and buses
        Upgrades.SPEED.registerItem(Blocks.IMPROVED_MAC.get(), 5);

        Upgrades.CAPACITY.registerItem(Items.IMPROVED_IMPORT_BUS.get(), 2);
        Upgrades.SPEED.registerItem(Items.IMPROVED_IMPORT_BUS.get(), 4);
        Upgrades.REDSTONE.registerItem(Items.IMPROVED_IMPORT_BUS.get(), 1);
        Upgrades.FUZZY.registerItem(Items.IMPROVED_IMPORT_BUS.get(), 1);
        Upgrades.INVERTER.registerItem(Items.IMPROVED_IMPORT_BUS.get(), 1);

        Upgrades.CAPACITY.registerItem(Items.IMPROVED_EXPORT_BUS.get(), 2);
        Upgrades.SPEED.registerItem(Items.IMPROVED_EXPORT_BUS.get(), 4);
        Upgrades.REDSTONE.registerItem(Items.IMPROVED_EXPORT_BUS.get(), 1);
        Upgrades.FUZZY.registerItem(Items.IMPROVED_EXPORT_BUS.get(), 1);
        Upgrades.CRAFTING.registerItem(Items.IMPROVED_EXPORT_BUS.get(), 1);

        Upgrades.FUZZY.registerItem(Blocks.PERFECT_INTERFACE.get(), 1);
        Upgrades.CRAFTING.registerItem(Blocks.PERFECT_INTERFACE.get(), 1);
        Upgrades.FUZZY.registerItem(Items.CABLE_PERFECT_INTERFACE.get(), 1);
        Upgrades.CRAFTING.registerItem(Items.CABLE_PERFECT_INTERFACE.get(), 1);
    }
}
