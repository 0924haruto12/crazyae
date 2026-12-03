package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import appeng.container.SlotSemantic;
import appeng.fluids.client.gui.widgets.FluidSlotWidget;
import appeng.fluids.util.IAEFluidTank;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerTrashcan;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for all trashcan variants. Item trashcans use normal ghost slots added
 * by the container; fluid trashcans get custom fluid slot widgets here.
 */
public class GuiTrashcan extends CrazyAEBaseScreen<ContainerTrashcan> {
    public GuiTrashcan(ContainerTrashcan container, PlayerInventory playerInventory, ITextComponent title,
                       ScreenStyle style) {
        super(container, playerInventory, title, style);

        if (container.getKind() == TrashcanType.FLUIDS) {
            IAEFluidTank config = container.getFluidConfigInventory();
            if (config != null) {
                for (int i = 0; i < config.getSlots(); i++) {
                    this.addSlot(new FluidSlotWidget(config, i), SlotSemantic.CONFIG);
                }
            }
        }
    }
}
