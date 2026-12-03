package dev.beecube31.crazyae2.client.gui;

import appeng.api.config.Upgrades;
import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.UpgradesPanel;
import appeng.container.AEBaseContainer;
import appeng.container.SlotSemantic;
import appeng.core.localization.GuiText;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.beecube31.crazyae2.common.enums.CrazyUpgradeType;
import dev.beecube31.crazyae2.core.config.CrazyAEClientConfig;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

/**
 * Shared CrazyAE screen: adds the AE2 upgrade panel (when upgrade slots are
 * present) and applies the optional colorizer tint to the GUI background.
 */
public abstract class CrazyAEBaseScreen<T extends AEBaseContainer> extends AEBaseScreen<T> {
    private int colorizedRed = 255;
    private int colorizedGreen = 255;
    private int colorizedBlue = 255;

    protected CrazyAEBaseScreen(T container, PlayerInventory playerInventory, ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);

        if (!container.getSlots(SlotSemantic.UPGRADE).isEmpty()) {
            this.widgets.add("upgrades", new UpgradesPanel(container.getSlots(SlotSemantic.UPGRADE),
                    this::getCompatibleUpgrades));
        }

        this.updateColorizingSettings();
    }

    public void updateColorizingSettings() {
        if (CrazyAEClientConfig.CLIENT != null && CrazyAEClientConfig.CLIENT.isColorizingEnabled()) {
            this.colorizedRed = CrazyAEClientConfig.CLIENT.colorizerColorRed.get();
            this.colorizedGreen = CrazyAEClientConfig.CLIENT.colorizerColorGreen.get();
            this.colorizedBlue = CrazyAEClientConfig.CLIENT.colorizerColorBlue.get();
        } else {
            this.colorizedRed = 255;
            this.colorizedGreen = 255;
            this.colorizedBlue = 255;
        }
    }

    protected List<ITextComponent> getCompatibleUpgrades() {
        Item machineItem = this.getMachineItem();
        List<ITextComponent> list = new ArrayList<>();
        list.add(GuiText.CompatibleUpgrades.text());

        if (machineItem != null) {
            for (Upgrades upgrade : Upgrades.values()) {
                for (Upgrades.Supported supported : upgrade.getSupported()) {
                    if (supported.isSupported(machineItem)) {
                        list.add(GuiText.CompatibleUpgrade.text(upgrade.getDisplayName(), supported.getMaxCount())
                                .withStyle(TextFormatting.GRAY));
                        break;
                    }
                }
            }
        }

        for (CrazyUpgradeType type : CrazyUpgradeType.values()) {
            list.add(new StringTextComponent(type.getDisplayName().getString() + " (" + type.getMaxInstalled() + ")")
                    .withStyle(TextFormatting.GRAY));
        }

        return list;
    }

    private Item getMachineItem() {
        Object target = this.getMenu().getTarget();
        if (target instanceof TileEntity) {
            return ((TileEntity) target).getBlockState().getBlock().asItem();
        }
        return null;
    }

    @Override
    public void drawBG(@Nonnull MatrixStack matrixStack, int offsetX, int offsetY, int mouseX, int mouseY,
                       float partialTicks) {
        boolean tint = this.colorizedRed != 255 || this.colorizedGreen != 255 || this.colorizedBlue != 255;
        if (tint) {
            RenderSystem.color4f(this.colorizedRed / 255.0F, this.colorizedGreen / 255.0F,
                    this.colorizedBlue / 255.0F, 1.0F);
        }

        super.drawBG(matrixStack, offsetX, offsetY, mouseX, mouseY, partialTicks);

        if (tint) {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
