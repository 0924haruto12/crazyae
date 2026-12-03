package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerBigCrystalCharger;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerColorizer;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerDriveImproved;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedCondenser;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedIOPort;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerTrashcan;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.fml.RegistryObject;

/**
 * CrazyAE container type definitions.
 */
public final class Containers {
    public static final RegistryObject<ContainerType<ContainerTrashcan>> TRASHCAN =
            CrazyAE.CONTAINERS.register("trashcan", () -> ContainerTrashcan.TYPE);

    public static final RegistryObject<ContainerType<ContainerColorizer>> COLORIZER =
            CrazyAE.CONTAINERS.register("colorizer", () -> ContainerColorizer.TYPE);

    public static final RegistryObject<ContainerType<ContainerDriveImproved>> IMPROVED_DRIVE =
            CrazyAE.CONTAINERS.register("improved_drive", () -> ContainerDriveImproved.TYPE);

    public static final RegistryObject<ContainerType<ContainerBigCrystalCharger>> IMPROVED_CRYSTAL_CHARGER =
            CrazyAE.CONTAINERS.register("improved_crystal_charger", () -> ContainerBigCrystalCharger.TYPE);

    public static final RegistryObject<ContainerType<ContainerImprovedIOPort>> IMPROVED_IO_PORT =
            CrazyAE.CONTAINERS.register("improved_io_port", () -> ContainerImprovedIOPort.TYPE);

    public static final RegistryObject<ContainerType<ContainerImprovedCondenser>> IMPROVED_CONDENSER =
            CrazyAE.CONTAINERS.register("improved_condenser", () -> ContainerImprovedCondenser.TYPE);

    private Containers() {
    }

    public static void init() {
    }
}
