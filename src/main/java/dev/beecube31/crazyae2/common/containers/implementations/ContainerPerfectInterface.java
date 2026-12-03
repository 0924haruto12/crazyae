package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.FuzzyMode;
import appeng.api.config.SecurityPermissions;
import appeng.api.config.Settings;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.slot.AppEngSlot;
import appeng.container.slot.FakeSlot;
import appeng.container.slot.RestrictedInputSlot;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.interfaces.PerfectInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PerfectInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.items.IItemHandler;

/**
 * Container for the perfect interface. It exposes 36 configuration slots (the
 * desired stock), 36 storage slots and a single upgrade slot.
 */
public class ContainerPerfectInterface extends CrazyAEBaseContainer {
    public static final String ACTION_ADJUST_AMOUNT = "crazyaeAdjustConfigAmount";

    public static final int OP_INCREASE = 0;
    public static final int OP_DECREASE = 1;
    public static final int OP_DOUBLE = 2;
    public static final int OP_HALVE = 3;

    public static final ContainerType<ContainerPerfectInterface> TYPE = CrazyContainerTypeBuilder
            .<ContainerPerfectInterface, PerfectInterfaceHost>create(ContainerPerfectInterface::new,
                    PerfectInterfaceHost.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> new TranslationTextComponent("i18n.crazyae.perfect_interface"))
            .build("perfect_interface");

    private final PerfectInterfaceHost host;

    @GuiSync(0)
    public FuzzyMode fzMode = FuzzyMode.IGNORE_ALL;

    public ContainerPerfectInterface(ContainerType<ContainerPerfectInterface> type, int id,
                                     PlayerInventory playerInventory, PerfectInterfaceHost host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler config = host.getInventoryByName("config");
        for (int i = 0; i < PerfectInterfaceLogic.SLOTS; i++) {
            this.addSlot(new FakeSlot(config, i), SlotSemantic.CONFIG);
        }

        IItemHandler storage = host.getInventoryByName("storage");
        for (int i = 0; i < PerfectInterfaceLogic.SLOTS; i++) {
            this.addSlot(new AppEngSlot(storage, i), SlotSemantic.STORAGE);
        }

        IItemHandler upgrades = host.getInventoryByName("upgrades");
        for (int i = 0; i < upgrades.getSlots(); i++) {
            AppEngSlot slot = new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.UPGRADES, upgrades, i);
            slot.setNotDraggable();
            this.addSlot(slot, SlotSemantic.UPGRADE);
        }

        this.createPlayerInventorySlots(playerInventory);
        this.registerClientAction(ACTION_ADJUST_AMOUNT, Integer.class, this::applyAdjustAmount);
    }

    public ContainerPerfectInterface(int id, PlayerInventory playerInventory, PerfectInterfaceHost host) {
        this(Containers.PERFECT_INTERFACE.get(), id, playerInventory, host);
    }

    public PerfectInterfaceHost getHost() {
        return this.host;
    }

    public FuzzyMode getFuzzyMode() {
        return this.fzMode;
    }

    /**
     * Changes the configured amount of a slot. Called by the GUI; client side
     * calls are forwarded to the server through a registered client action.
     */
    public void adjustConfigAmount(int slot, int op) {
        if (this.isClient()) {
            this.sendClientAction(ACTION_ADJUST_AMOUNT, (slot << 2) | (op & 3));
            return;
        }

        this.applyAdjustAmount((slot << 2) | (op & 3));
    }

    private void applyAdjustAmount(Integer packed) {
        int slot = packed >> 2;
        int op = packed & 3;

        IItemHandler config = this.host.getInventoryByName("config");
        if (slot < 0 || slot >= config.getSlots()) {
            return;
        }

        ItemStack current = config.getStackInSlot(slot);
        if (current.isEmpty()) {
            return;
        }

        long amount = current.getCount();
        long next;
        switch (op) {
            case OP_INCREASE:
                next = amount + 1;
                break;
            case OP_DECREASE:
                next = amount - 1;
                break;
            case OP_DOUBLE:
                next = amount * 2;
                break;
            default:
                next = amount / 2;
                break;
        }

        next = Math.max(1, Math.min(64, next));
        if (next == amount) {
            return;
        }

        ItemStack updated = current.copy();
        updated.setCount((int) next);
        this.host.getConfig().setStackInSlot(slot, updated);
        this.host.saveChanges();
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);

        if (this.isServer()) {
            this.fzMode = (FuzzyMode) this.host.getConfigManager().getSetting(Settings.FUZZY_MODE);
        }

        super.broadcastChanges();
    }

    public boolean hasUpgrade(appeng.api.config.Upgrades upgrade) {
        return this.host.getInstalledUpgrades(upgrade) > 0;
    }
}
