package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerDriveImproved;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the 35 slot improved drive. It reuses AE2's priority sub-screen.
 */
public class GuiImprovedDrive extends CrazyAEBaseScreen<ContainerDriveImproved> {
    public GuiImprovedDrive(ContainerDriveImproved container, PlayerInventory playerInventory, ITextComponent title,
                            ScreenStyle style) {
        super(container, playerInventory, title, style);
        this.widgets.addOpenPriorityButton();
    }
}
