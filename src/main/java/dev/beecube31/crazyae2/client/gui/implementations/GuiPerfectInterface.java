package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.container.SlotSemantic;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerPerfectInterface;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.text.ITextComponent;

import java.util.List;

/**
 * GUI for the perfect interface. The 36 configuration and 36 storage slots are
 * interleaved (config row, storage row, config row, ...) which the plain slot
 * grid style cannot express, so they are re-positioned after the base screen
 * laid them out.
 */
public class GuiPerfectInterface extends CrazyAEBaseScreen<ContainerPerfectInterface> {
    private static final int LEFT = 8;
    private static final int CONFIG_TOP = 23;
    private static final int STORAGE_TOP = 41;
    private static final int ROW_PAIR = 36;

    private final SettingToggleButton<FuzzyMode> fuzzyMode;

    public GuiPerfectInterface(ContainerPerfectInterface container, PlayerInventory playerInventory,
                               ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);

        this.widgets.addOpenPriorityButton();

        this.fuzzyMode = new ServerSettingToggleButton<>(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        this.addToLeftToolbar(this.fuzzyMode);
    }

    @Override
    protected void init() {
        super.init();

        List<Slot> config = this.getMenu().getSlots(SlotSemantic.CONFIG);
        for (int i = 0; i < config.size(); i++) {
            Slot slot = config.get(i);
            slot.x = LEFT + (i % 9) * 18;
            slot.y = CONFIG_TOP + (i / 9) * ROW_PAIR;
        }

        List<Slot> storage = this.getMenu().getSlots(SlotSemantic.STORAGE);
        for (int i = 0; i < storage.size(); i++) {
            Slot slot = storage.get(i);
            slot.x = LEFT + (i % 9) * 18;
            slot.y = STORAGE_TOP + (i / 9) * ROW_PAIR;
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.fuzzyMode.set(this.getMenu().getFuzzyMode());
        this.fuzzyMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.FUZZY));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (delta != 0 && hasShiftDown() && this.hoveredSlot != null
                && this.getMenu().getSlots(SlotSemantic.CONFIG).contains(this.hoveredSlot)) {
            boolean up = delta > 0;
            int op = hasControlDown()
                    ? (up ? ContainerPerfectInterface.OP_DOUBLE : ContainerPerfectInterface.OP_HALVE)
                    : (up ? ContainerPerfectInterface.OP_INCREASE : ContainerPerfectInterface.OP_DECREASE);

            int times = Math.max(1, (int) Math.round(Math.abs(delta)));
            for (int i = 0; i < times; i++) {
                this.getMenu().adjustConfigAmount(this.hoveredSlot.index, op);
            }
            return true;
        }

        return super.mouseScrolled(mouseX, mouseY, delta);
    }
}
