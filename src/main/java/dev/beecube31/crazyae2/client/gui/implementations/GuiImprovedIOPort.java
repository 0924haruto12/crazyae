package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.api.config.FullnessMode;
import appeng.api.config.OperationMode;
import appeng.api.config.RedstoneMode;
import appeng.api.config.Settings;
import appeng.api.config.Upgrades;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerImprovedIOPort;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;

/**
 * GUI for the improved IO port: fullness mode, redstone mode and
 * import/export mode buttons, matching AE2's IO port controls.
 */
public class GuiImprovedIOPort extends CrazyAEBaseScreen<ContainerImprovedIOPort> {
    private final SettingToggleButton<FullnessMode> fullMode;
    private final SettingToggleButton<OperationMode> operationMode;
    private final SettingToggleButton<RedstoneMode> redstoneMode;

    public GuiImprovedIOPort(ContainerImprovedIOPort container, PlayerInventory playerInventory,
                             ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);

        this.fullMode = new ServerSettingToggleButton<>(Settings.FULLNESS_MODE, FullnessMode.EMPTY);
        this.addToLeftToolbar(this.fullMode);

        this.redstoneMode = new ServerSettingToggleButton<>(Settings.REDSTONE_CONTROLLED, RedstoneMode.IGNORE);
        this.addToLeftToolbar(this.redstoneMode);

        this.operationMode = new ServerSettingToggleButton<>(Settings.OPERATION_MODE, OperationMode.EMPTY);
        this.widgets.add("operationMode", this.operationMode);
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.fullMode.set(this.getMenu().getFullMode());
        this.operationMode.set(this.getMenu().getOperationMode());
        this.redstoneMode.set(this.getMenu().getRedstoneMode());
        this.redstoneMode.setVisibility(this.getMenu().hasUpgrade(Upgrades.REDSTONE));
    }
}
