package dev.beecube31.crazyae2.common.networking.packets;

import appeng.api.config.Settings;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.container.AEBaseContainer;
import appeng.util.EnumCycler;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server-bound packet that rotates a machine setting (redstone mode, fuzzy
 * mode, ...) on the currently open container's host.
 */
public class PacketConfigButton {
    private final Settings option;
    private final boolean backwards;

    public PacketConfigButton(PacketBuffer buffer) {
        this.option = Settings.values()[buffer.readInt()];
        this.backwards = buffer.readBoolean();
    }

    public PacketConfigButton(Settings option, boolean backwards) {
        this.option = option;
        this.backwards = backwards;
    }

    public static void encode(PacketConfigButton packet, PacketBuffer buffer) {
        buffer.writeInt(packet.option.ordinal());
        buffer.writeBoolean(packet.backwards);
    }

    public static void handle(PacketConfigButton packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            PlayerEntity player = context.getSender();
            if (player == null || !(player.containerMenu instanceof AEBaseContainer)) {
                return;
            }

            Object target = ((AEBaseContainer) player.containerMenu).getTarget();
            if (target instanceof IConfigurableObject) {
                IConfigManager manager = ((IConfigurableObject) target).getConfigManager();
                Enum<?> setting = manager.getSetting(packet.option);
                if (setting != null) {
                    Enum<?> newState = rotate(packet.option, setting, packet.backwards);
                    manager.putSetting(packet.option, newState);
                }
            }
        });
        context.setPacketHandled(true);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Enum<?> rotate(Settings option, Enum<?> setting, boolean backwards) {
        return EnumCycler.rotateEnum((Enum) setting, backwards, (java.util.EnumSet) option.getPossibleValues());
    }
}
