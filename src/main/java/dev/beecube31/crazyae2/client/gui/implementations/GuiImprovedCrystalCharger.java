package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ProgressBar;
import appeng.core.localization.GuiText;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerBigCrystalCharger;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the improved crystal charger with a vertical progress bar.
 */
public class GuiImprovedCrystalCharger extends CrazyAEBaseScreen<ContainerBigCrystalCharger> {
    public GuiImprovedCrystalCharger(ContainerBigCrystalCharger container, PlayerInventory playerInventory,
                                     ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);
        this.widgets.add("progressBar", new ProgressBar(container, style.getImage("progressBar"),
                ProgressBar.Direction.VERTICAL, GuiText.StoredEnergy.text()));
    }
}
