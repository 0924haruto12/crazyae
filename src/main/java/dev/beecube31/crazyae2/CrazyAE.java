package dev.beecube31.crazyae2;

import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.common.registration.definitions.Items;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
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

        LOGGER.info("CrazyAE constructor: {} items, {} blocks, {} tile entities queued",
                ITEMS.getEntries().size(), BLOCKS.getEntries().size(), TILE_ENTITIES.getEntries().size());

        final IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        TILE_ENTITIES.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("CrazyAE 1.16.5 port loaded with {} registered items", ITEMS.getEntries().size());
    }
}
