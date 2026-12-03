package dev.beecube31.crazyae2.client;

import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.client.gui.implementations.GuiColorizer;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedCondenser;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedCrystalCharger;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedDrive;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedIOPort;
import dev.beecube31.crazyae2.client.gui.implementations.GuiTrashcan;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerBigCrystalCharger;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerColorizer;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerDriveImproved;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedCondenser;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedIOPort;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerTrashcan;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.core.config.CrazyAEClientConfig;
import net.minecraft.client.gui.ScreenManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.io.IOException;

/**
 * Client-side setup: container -> screen registration and style loading.
 */
@Mod.EventBusSubscriber(modid = Tags.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    public static void registerConfig() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, CrazyAEClientConfig.CLIENT_SPEC);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ScreenManager.<ContainerTrashcan, GuiTrashcan>register(Containers.TRASHCAN.get(),
                    (container, playerInventory, title) -> new GuiTrashcan(container, playerInventory, title,
                            loadStyle("/screens/crazyae_trashcan.json")));

            ScreenManager.<ContainerColorizer, GuiColorizer>register(Containers.COLORIZER.get(),
                    (container, playerInventory, title) -> new GuiColorizer(container, playerInventory, title,
                            loadStyle("/screens/crazyae_colorizer.json")));

            ScreenManager.<ContainerDriveImproved, GuiImprovedDrive>register(Containers.IMPROVED_DRIVE.get(),
                    (container, playerInventory, title) -> new GuiImprovedDrive(container, playerInventory, title,
                            loadStyle("/screens/crazyae_improved_drive.json")));

            ScreenManager.<ContainerBigCrystalCharger, GuiImprovedCrystalCharger>register(
                    Containers.IMPROVED_CRYSTAL_CHARGER.get(),
                    (container, playerInventory, title) -> new GuiImprovedCrystalCharger(container, playerInventory,
                            title, loadStyle("/screens/crazyae_improved_crystal_charger.json")));

            ScreenManager.<ContainerImprovedIOPort, GuiImprovedIOPort>register(Containers.IMPROVED_IO_PORT.get(),
                    (container, playerInventory, title) -> new GuiImprovedIOPort(container, playerInventory, title,
                            loadStyle("/screens/crazyae_improved_io_port.json")));

            ScreenManager.<ContainerImprovedCondenser, GuiImprovedCondenser>register(
                    Containers.IMPROVED_CONDENSER.get(),
                    (container, playerInventory, title) -> new GuiImprovedCondenser(container, playerInventory,
                            title, loadStyle("/screens/crazyae_improved_condenser.json")));
        });
    }

    private static ScreenStyle loadStyle(String path) {
        try {
            return StyleManager.loadStyleDoc(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read CrazyAE screen style: " + path, e);
        }
    }
}
