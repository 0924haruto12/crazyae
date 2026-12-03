package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.SecurityPermissions;
import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.slot.AppEngSlot;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.interfaces.PatternsInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PatternsInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the patterns interface: 72 encoded pattern slots and a nine slot
 * return buffer that holds items which could not be pushed yet.
 */
public class ContainerPatternsInterface extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerPatternsInterface> TYPE = CrazyContainerTypeBuilder
            .<ContainerPatternsInterface, PatternsInterfaceHost>create(ContainerPatternsInterface::new,
                    PatternsInterfaceHost.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("i18n.crazyae.pattern_interface"))
            .build("patterns_interface");

    private final PatternsInterfaceHost host;

    @GuiSync(0)
    public YesNo blockingMode = YesNo.NO;

    public ContainerPatternsInterface(ContainerType<ContainerPatternsInterface> type, int id,
                                      PlayerInventory playerInventory, PatternsInterfaceHost host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler patterns = host.getInventoryByName("patterns");
        for (int i = 0; i < PatternsInterfaceLogic.PATTERN_SLOTS; i++) {
            this.addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.ENCODED_PATTERN,
                    patterns, i), SlotSemantic.ENCODED_PATTERN);
        }

        IItemHandler returns = host.getInventoryByName("returnInv");
        for (int i = 0; i < PatternsInterfaceLogic.RETURN_SLOTS; i++) {
            this.addSlot(new AppEngSlot(returns, i), SlotSemantic.STORAGE);
        }

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerPatternsInterface(int id, PlayerInventory playerInventory, PatternsInterfaceHost host) {
        this(Containers.PATTERNS_INTERFACE.get(), id, playerInventory, host);
    }

    public PatternsInterfaceHost getHost() {
        return this.host;
    }

    public YesNo getBlockingMode() {
        return this.blockingMode;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);

        if (this.isServer() && this.host.getConfigManager().getSettings().contains(Settings.BLOCK)) {
            this.blockingMode = (YesNo) this.host.getConfigManager().getSetting(Settings.BLOCK);
        }

        super.broadcastChanges();
    }
}
