package dev.beecube31.crazyae2.common.networking.packets;

import appeng.container.AEBaseContainer;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/**
 * Server-bound packet that switches the open CrazyAE/AE2 container while
 * re-using the locator of the currently open container (for example opening
 * the priority screen from a machine GUI).
 */
public class PacketSwitchGuis {
    private final ResourceLocation containerType;

    public PacketSwitchGuis(PacketBuffer buffer) {
        this.containerType = buffer.readResourceLocation();
    }

    public PacketSwitchGuis(ContainerType<?> containerType) {
        this.containerType = containerType.getRegistryName();
    }

    public static void encode(PacketSwitchGuis packet, PacketBuffer buffer) {
        buffer.writeResourceLocation(packet.containerType);
    }

    public static void handle(PacketSwitchGuis packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            PlayerEntity player = context.getSender();
            if (player == null) {
                return;
            }

            ContainerType<?> newGui = ForgeRegistries.CONTAINERS.getValue(packet.containerType);
            if (newGui == null) {
                return;
            }

            if (player.containerMenu instanceof AEBaseContainer) {
                ContainerLocator locator = ((AEBaseContainer) player.containerMenu).getLocator();
                if (locator != null) {
                    ContainerOpener.openContainer(newGui, player, locator);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
