package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.api.config.Settings;
import appeng.api.config.YesNo;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerPatternsInterface;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the patterns interface. The 72 pattern slots and nine return slots are
 * positioned by the screen style; only the priority and blocking controls are
 * added here.
 */
public class GuiPatternsInterface extends CrazyAEBaseScreen<ContainerPatternsInterface> {
    private final SettingToggleButton<YesNo> blockingMode;

    public GuiPatternsInterface(ContainerPatternsInterface container, PlayerInventory playerInventory,
                                ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);

        this.widgets.addOpenPriorityButton();

        this.blockingMode = new ServerSettingToggleButton<>(Settings.BLOCK, YesNo.NO);
        this.addToLeftToolbar(this.blockingMode);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.blockingMode.set(this.getMenu().getBlockingMode());
    }
}
