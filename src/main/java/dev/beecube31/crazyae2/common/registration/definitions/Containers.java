package dev.beecube31.crazyae2.common.registration.definitions;

import dev.beecube31.crazyae2.CrazyAE;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerColorizer;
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

    private Containers() {
    }

    public static void init() {
    }
}
