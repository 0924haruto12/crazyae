package dev.beecube31.crazyae2.client;

import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import appeng.parts.automation.ExportBusPart;
import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.common.registration.definitions.Blocks;
import dev.beecube31.crazyae2.client.gui.implementations.GuiColorizer;
import dev.beecube31.crazyae2.client.gui.implementations.GuiCraftingUnitsCombiner;
import dev.beecube31.crazyae2.client.gui.implementations.GuiIOBus;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedCondenser;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedCrystalCharger;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedDrive;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedIOPort;
import dev.beecube31.crazyae2.client.gui.implementations.GuiImprovedMAC;
import dev.beecube31.crazyae2.client.gui.implementations.GuiPatternsInterface;
import dev.beecube31.crazyae2.client.gui.implementations.GuiPerfectInterface;
import dev.beecube31.crazyae2.client.gui.implementations.GuiQuantumCPU;
import dev.beecube31.crazyae2.client.gui.implementations.GuiQuantumCPUCraftingBlocks;
import dev.beecube31.crazyae2.client.gui.implementations.GuiTrashcan;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerBigCrystalCharger;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerColorizer;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerCraftingUnitsCombiner;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerDriveImproved;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerIOBus;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedCondenser;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedIOPort;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedMAC;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerPatternsInterface;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerPerfectInterface;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerQuantumCPU;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerQuantumCPUCraftingBlocks;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerTrashcan;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.core.config.CrazyAEClientConfig;
import net.minecraft.client.gui.ScreenManager;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderTypeLookup;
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
            // The improved molecular assembler model uses a cutout texture.
            RenderTypeLookup.setRenderLayer(Blocks.IMPROVED_MAC.get(), RenderType.cutout());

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

            ScreenManager.<ContainerImprovedMAC, GuiImprovedMAC>register(Containers.IMPROVED_MAC.get(),
                    (container, playerInventory, title) -> new GuiImprovedMAC(container, playerInventory, title,
                            loadStyle("/screens/crazyae_improved_mac.json")));

            ScreenManager.<ContainerPerfectInterface, GuiPerfectInterface>register(Containers.PERFECT_INTERFACE.get(),
                    (container, playerInventory, title) -> new GuiPerfectInterface(container, playerInventory, title,
                            loadStyle("/screens/crazyae_perfect_interface.json")));

            ScreenManager.<ContainerPatternsInterface, GuiPatternsInterface>register(
                    Containers.PATTERNS_INTERFACE.get(),
                    (container, playerInventory, title) -> new GuiPatternsInterface(container, playerInventory,
                            title, loadStyle("/screens/crazyae_patterns_interface.json")));

            ScreenManager.<ContainerIOBus, GuiIOBus>register(Containers.IO_BUS.get(),
                    (container, playerInventory, title) -> new GuiIOBus(container, playerInventory, title,
                            container.getHost() instanceof ExportBusPart
                                    ? loadStyle("/screens/crazyae_improved_export_bus.json")
                                    : loadStyle("/screens/crazyae_improved_import_bus.json")));

            ScreenManager.<ContainerCraftingUnitsCombiner, GuiCraftingUnitsCombiner>register(
                    Containers.CRAFTING_UNITS_COMBINER.get(),
                    (container, playerInventory, title) -> new GuiCraftingUnitsCombiner(container, playerInventory,
                            title, loadStyle("/screens/crazyae_crafting_units_combiner.json")));

            ScreenManager.<ContainerQuantumCPU, GuiQuantumCPU>register(Containers.QUANTUM_CPU.get(),
                    (container, playerInventory, title) -> new GuiQuantumCPU(container, playerInventory, title,
                            loadStyle("/screens/crazyae_quantum_cpu.json")));

            ScreenManager.<ContainerQuantumCPUCraftingBlocks, GuiQuantumCPUCraftingBlocks>register(
                    Containers.QUANTUM_CPU_CRAFTING_BLOCKS.get(),
                    (container, playerInventory, title) -> new GuiQuantumCPUCraftingBlocks(container,
                            playerInventory, title, loadStyle("/screens/crazyae_quantum_cpu_crafting_blocks.json")));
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
