package dev.beecube31.crazyae2.common.networking.packets;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import appeng.container.AEBaseContainer;
import appeng.container.SlotSemantic;
import dev.beecube31.crazyae2.common.tile.crafting.TileQuantumCPU;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * Server-bound request from a pattern encoding terminal: move the currently
 * encoded pattern into the first quantum CPU on the network with a free slot.
 */
public class PacketQuantumCpuFastPlace {

    public PacketQuantumCpuFastPlace() {
    }

    public PacketQuantumCpuFastPlace(PacketBuffer buffer) {
    }

    public static void encode(PacketQuantumCpuFastPlace packet, PacketBuffer buffer) {
    }

    public static void handle(PacketQuantumCpuFastPlace packet, Supplier<NetworkEvent.Context> contextSupplier) {
        final NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            final PlayerEntity player = context.getSender();
            if (player == null || !(player.containerMenu instanceof AEBaseContainer)) {
                return;
            }

            final AEBaseContainer container = (AEBaseContainer) player.containerMenu;
            final List<Slot> slots = container.getSlots(SlotSemantic.ENCODED_PATTERN);
            if (slots.isEmpty()) {
                return;
            }

            Slot targetSlot = null;
            ItemStack pattern = ItemStack.EMPTY;
            for (final Slot slot : slots) {
                if (!slot.getItem().isEmpty()) {
                    targetSlot = slot;
                    pattern = slot.getItem();
                    break;
                }
            }

            if (targetSlot == null || pattern.isEmpty()) {
                return;
            }

            if (!TileQuantumCPU.isSupportedPattern(pattern, player.level)) {
                player.displayClientMessage(new TranslationTextComponent(
                        "gui.crazyae.quantum_cpu.wrong_pattern"), true);
                return;
            }

            final Object target = container.getTarget();
            final IGrid grid;
            if (target instanceof IActionHost) {
                final IGridNode node = ((IActionHost) target).getActionableNode();
                grid = node == null ? null : node.getGrid();
            } else {
                grid = null;
            }

            if (grid == null) {
                return;
            }

            for (final IGridNode node : grid.getMachines(TileQuantumCPU.class)) {
                if (!(node.getMachine() instanceof TileQuantumCPU)) {
                    continue;
                }

                final TileQuantumCPU cpu = (TileQuantumCPU) node.getMachine();
                final ItemStack remainder = cpu.acceptPattern(pattern.copy());
                if (remainder.isEmpty()) {
                    targetSlot.set(ItemStack.EMPTY);
                    container.broadcastChanges();
                    return;
                }
            }

            player.displayClientMessage(new TranslationTextComponent(
                    "gui.crazyae.quantum_cpu.no_free_cpu"), true);
        });
        context.setPacketHandled(true);
    }
}
