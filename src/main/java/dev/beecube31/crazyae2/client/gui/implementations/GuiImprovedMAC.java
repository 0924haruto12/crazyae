package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedMAC;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the improved molecular assembler. The layout is fully data driven, so
 * only the upgrade panel from the base screen is added here.
 */
public class GuiImprovedMAC extends CrazyAEBaseScreen<ContainerImprovedMAC> {
    public GuiImprovedMAC(ContainerImprovedMAC container, PlayerInventory playerInventory, ITextComponent title,
                          ScreenStyle style) {
        super(container, playerInventory, title, style);
    }
}
