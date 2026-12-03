package dev.beecube31.crazyae2.common.networking;

import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.common.networking.packets.PacketConfigButton;
import dev.beecube31.crazyae2.common.networking.packets.PacketQuantumCpuFastPlace;
import dev.beecube31.crazyae2.common.networking.packets.PacketSwitchGuis;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * CrazyAE's own Forge simple channel. Packets are registered explicitly so
 * additional CrazyAE machine packets can be added without touching this
 * bootstrap class.
 */
public final class CrazyNetworkHandler {
    private static final String PROTOCOL_VERSION = "1";
    private static int nextPacketId;
    private static SimpleChannel channel;

    private CrazyNetworkHandler() {
    }

    public static void register() {
        if (channel != null) {
            return;
        }

        channel = NetworkRegistry.newSimpleChannel(
                new ResourceLocation(Tags.MODID, "main"),
                () -> PROTOCOL_VERSION,
                PROTOCOL_VERSION::equals,
                PROTOCOL_VERSION::equals);

        registerMessage(PacketSwitchGuis.class, PacketSwitchGuis::encode, PacketSwitchGuis::new,
                PacketSwitchGuis::handle);
        registerMessage(PacketConfigButton.class, PacketConfigButton::encode, PacketConfigButton::new,
                PacketConfigButton::handle);
        registerMessage(PacketQuantumCpuFastPlace.class, PacketQuantumCpuFastPlace::encode,
                PacketQuantumCpuFastPlace::new, PacketQuantumCpuFastPlace::handle);
    }

    public static <T> void registerMessage(Class<T> packetClass,
                                           BiConsumer<T, PacketBuffer> encoder,
                                           Function<PacketBuffer, T> decoder,
                                           BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        channel.registerMessage(nextPacketId++, packetClass, encoder, decoder, handler);
    }

    public static SimpleChannel getChannel() {
        return channel;
    }
}
