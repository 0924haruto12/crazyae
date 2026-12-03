package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.api.config.FuzzyMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.SchedulingMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.api.config.YesNo;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.parts.automation.ExportBusPart;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerIOBus;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * Shared GUI for the improved import and export buses. The export only settings
 * (craft only, scheduling mode) are created when the part supports them.
 */
public class GuiIOBus extends CrazyAEBaseScreen<ContainerIOBus> {
    private final SettingToggleButton<RedstoneMode> redstoneMode;
    private final SettingToggleButton<FuzzyMode> fuzzyMode;
    private final SettingToggleButton<YesNo> craftMode;
    private final SettingToggleButton<SchedulingMode> schedulingMode;

    public GuiIOBus(ContainerIOBus container, PlayerInventory playerInventory, ITextComponent title,
                    ScreenStyle style) {
        super(container, playerInventory, title, style);

        this.redstoneMode = new ServerSettingToggleButton<>(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.addToLeftToolbar(this.redstoneMode);

        this.fuzzyMode = new ServerSettingToggleButton<>(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        this.addToLeftToolbar(this.fuzzyMode);

        if (container.getHost() instanceof ExportBusPart) {
            this.craftMode = new ServerSettingToggleButton<>(Settings.CRAFT_ONLY, YesNo.NO);
            this.addToLeftToolbar(this.craftMode);

            this.schedulingMode = new ServerSettingToggleButton<>(Settings.SCHEDULING_MODE,
                    SchedulingMode.DEFAULT);
            this.addToLeftToolbar(this.schedulingMode);
        } else {
            this.craftMode = null;
            this.schedulingMode = null;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.redstoneMode.set(this.getMenu().getRedStoneMode());
        this.redstoneMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.REDSTONE));

        this.fuzzyMode.set(this.getMenu().getFuzzyMode());
        this.fuzzyMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.FUZZY));

        if (this.craftMode != null) {
            this.craftMode.set(this.getMenu().getCraftingMode());
            this.craftMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.CRAFTING));
        }

        if (this.schedulingMode != null) {
            this.schedulingMode.set(this.getMenu().getSchedulingMode());
            this.schedulingMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.CAPACITY));
        }
    }
}
