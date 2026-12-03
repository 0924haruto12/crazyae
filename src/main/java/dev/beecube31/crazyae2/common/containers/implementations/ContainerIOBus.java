package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.config.FuzzyMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.SchedulingMode;
import appeng.api.config.SecurityPermissions;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.config.YesNo;
import appeng.api.util.IConfigManager;
import appeng.container.SlotSemantic;
import appeng.container.guisync.GuiSync;
import appeng.container.slot.AppEngSlot;
import appeng.container.slot.FakeTypeOnlySlot;
import appeng.container.slot.IOptionalSlotHost;
import appeng.container.slot.OptionalTypeOnlyFakeSlot;
import appeng.container.slot.RestrictedInputSlot;
import appeng.parts.automation.SharedItemBusPart;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.items.IItemHandler;

/**
 * Shared container for the improved import and export buses. It mirrors AE2's
 * IO bus container but exposes five upgrade slots (two capacity cards) and
 * synchs redstone/fuzzy/craft/scheduling settings.
 */
public class ContainerIOBus extends CrazyAEBaseContainer implements IOptionalSlotHost {
    private static final int[] EXPAND_GROUPS = {1, 1, 1, 1, 2, 2, 2, 2};

    public static final ContainerType<ContainerIOBus> TYPE = CrazyContainerTypeBuilder
            .<ContainerIOBus, SharedItemBusPart>create(ContainerIOBus::new, SharedItemBusPart.class)
            .requirePermission(SecurityPermissions.BUILD)
            .withContainerTitle(host -> host.getItemStack().getHoverName())
            .build("io_bus");

    private final SharedItemBusPart host;

    @GuiSync(0)
    public RedstoneMode rsMode = RedstoneMode.IGNORE;
    @GuiSync(1)
    public FuzzyMode fzMode = FuzzyMode.IGNORE_ALL;
    @GuiSync(5)
    public YesNo cMode = YesNo.NO;
    @GuiSync(6)
    public SchedulingMode schedulingMode = SchedulingMode.DEFAULT;

    public ContainerIOBus(ContainerType<ContainerIOBus> type, int id, PlayerInventory playerInventory,
                          SharedItemBusPart host) {
        super(type, id, playerInventory, host);
        this.host = host;

        IItemHandler config = host.getInventoryByName("config");
        this.addSlot(new FakeTypeOnlySlot(config, 0), SlotSemantic.CONFIG);
        for (int i = 0; i < EXPAND_GROUPS.length; i++) {
            this.addSlot(new OptionalTypeOnlyFakeSlot(config, this, i + 1, EXPAND_GROUPS[i]),
                    SlotSemantic.CONFIG);
        }

        IItemHandler upgrades = host.getInventoryByName("upgrades");
        for (int i = 0; i < upgrades.getSlots(); i++) {
            AppEngSlot slot = new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.UPGRADES, upgrades, i);
            slot.setNotDraggable();
            this.addSlot(slot, SlotSemantic.UPGRADE);
        }

        this.createPlayerInventorySlots(playerInventory);
    }

    public ContainerIOBus(int id, PlayerInventory playerInventory, SharedItemBusPart host) {
        this(Containers.IO_BUS.get(), id, playerInventory, host);
    }

    public SharedItemBusPart getHost() {
        return this.host;
    }

    @Override
    public boolean isSlotEnabled(int idx) {
        int capacity = this.host.getInstalledUpgrades(Upgrades.CAPACITY);
        return capacity >= idx;
    }

    public boolean hasUpgrade(Upgrades upgrade) {
        return this.host.getInstalledUpgrades(upgrade) > 0;
    }

    public RedstoneMode getRedStoneMode() {
        return this.rsMode;
    }

    public FuzzyMode getFuzzyMode() {
        return this.fzMode;
    }

    public YesNo getCraftingMode() {
        return this.cMode;
    }

    public SchedulingMode getSchedulingMode() {
        return this.schedulingMode;
    }

    @Override
    public void broadcastChanges() {
        this.verifyPermissions(SecurityPermissions.BUILD, false);

        if (this.isServer()) {
            IConfigManager cm = this.host.getConfigManager();
            if (cm.getSettings().contains(Settings.REDSTONE_CONTROLLED)) {
                this.rsMode = (RedstoneMode) cm.getSetting(Settings.REDSTONE_CONTROLLED);
            }
            if (cm.getSettings().contains(Settings.FUZZY_MODE)) {
                this.fzMode = (FuzzyMode) cm.getSetting(Settings.FUZZY_MODE);
            }
            if (cm.getSettings().contains(Settings.CRAFT_ONLY)) {
                this.cMode = (YesNo) cm.getSetting(Settings.CRAFT_ONLY);
            }
            if (cm.getSettings().contains(Settings.SCHEDULING_MODE)) {
                this.schedulingMode = (SchedulingMode) cm.getSetting(Settings.SCHEDULING_MODE);
            }
        }

        super.broadcastChanges();
    }
}
