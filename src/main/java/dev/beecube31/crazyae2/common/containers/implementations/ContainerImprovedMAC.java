package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.container.SlotSemantic;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.crafting.TileImprovedMAC;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the improved molecular assembler: 45 pattern slots plus the
 * usual five upgrade slots.
 */
public class ContainerImprovedMAC extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerImprovedMAC> TYPE = CrazyContainerTypeBuilder
            .<ContainerImprovedMAC, TileImprovedMAC>create(ContainerImprovedMAC::new, TileImprovedMAC.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.improved_mac"))
            .build("improved_mac");

    private final TileImprovedMAC host;

    public ContainerImprovedMAC(ContainerType<ContainerImprovedMAC> type, int id, PlayerInventory playerInventory,
                                TileImprovedMAC host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler patterns = host.getInventoryByName("patterns");
        for (int i = 0; i < TileImprovedMAC.PATTERN_SLOTS; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.ENCODED_CRAFTING_PATTERN,
                    patterns, i), SlotSemantic.ENCODED_PATTERN);
        }

        this.setupUpgrades(host.getInventoryByName("upgrades"), TileImprovedMAC.UPGRADE_SLOTS);
        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerImprovedMAC(int id, PlayerInventory playerInventory, TileImprovedMAC host) {
        this(Containers.IMPROVED_MAC.get(), id, playerInventory, host);
    }

    public TileImprovedMAC getHost() {
        return this.host;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);
        super.broadcastChanges();
    }
}
