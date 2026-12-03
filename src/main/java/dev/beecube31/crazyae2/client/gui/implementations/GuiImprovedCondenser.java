package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.api.config.CondenserOutput;
import appeng.api.config.Settings;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.core.localization.GuiText;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedCondenser;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the improved condenser: output mode button and a vertical progress
 * bar for the stored power.
 */
public class GuiImprovedCondenser extends CrazyAEBaseScreen<ContainerImprovedCondenser> {
    private final SettingToggleButton<CondenserOutput> mode;

    public GuiImprovedCondenser(ContainerImprovedCondenser container, PlayerInventory playerInventory,
                                ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);

        this.mode = new ServerSettingToggleButton<>(Settings.CONDENSER_OUTPUT, container.getOutput());
        this.widgets.add("mode", this.mode);
        this.widgets.add("progressBar", new ProgressBar(container, style.getImage("progressBar"),
                ProgressBar.Direction.VERTICAL, GuiText.StoredEnergy.text()));
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.mode.set(this.getMenu().getOutput());
    }
}
