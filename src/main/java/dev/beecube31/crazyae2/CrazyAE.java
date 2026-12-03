package dev.beecube31.crazyae2;

import dev.beecube31.crazyae2.common.registration.definitions.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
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

    public static final ItemGroup CREATIVE_TAB = new ItemGroup(Tags.MODID) {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(Items.STORAGE_CELL_1MB.get());
        }
    };

    public CrazyAE() {
        Items.init();
        LOGGER.info("CrazyAE constructor: {} items queued", ITEMS.getEntries().size());
        final IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("CrazyAE 1.16.5 port loaded with {} registered items", ITEMS.getEntries().size());
    }
}
