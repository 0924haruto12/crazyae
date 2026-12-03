package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerColorizer;
import dev.beecube31.crazyae2.core.config.CrazyAEClientConfig;
import net.minecraft.client.gui.widget.AbstractSlider;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

import java.util.function.IntConsumer;

/**
 * Simple, functional RGB colorizer GUI. It edits the client GUI color stored in
 * {@link CrazyAEClientConfig}; all CrazyAE screens pick the tint up through
 * {@link CrazyAEBaseScreen}.
 */
public class GuiColorizer extends CrazyAEBaseScreen<ContainerColorizer> {
    public GuiColorizer(ContainerColorizer container, PlayerInventory playerInventory, ITextComponent title,
                        ScreenStyle style) {
        super(container, playerInventory, title, style);
    }

    @Override
    protected void init() {
        super.init();

        final CrazyAEClientConfig.Client config = CrazyAEClientConfig.CLIENT;
        final int x = this.leftPos + 40;
        final int y = this.topPos + 26;

        this.addButton(new ColorSlider(x, y, 120, 16, "R", config.colorizerColorRed.get(),
                value -> {
                    config.colorizerColorRed.set(value);
                    this.updateColorizingSettings();
                }));
        this.addButton(new ColorSlider(x, y + 20, 120, 16, "G", config.colorizerColorGreen.get(),
                value -> {
                    config.colorizerColorGreen.set(value);
                    this.updateColorizingSettings();
                }));
        this.addButton(new ColorSlider(x, y + 40, 120, 16, "B", config.colorizerColorBlue.get(),
                value -> {
                    config.colorizerColorBlue.set(value);
                    this.updateColorizingSettings();
                }));

        this.addButton(new Button(this.leftPos + 40, this.topPos + 88, 120, 20,
                new StringTextComponent("Done"), button -> this.onClose()));
    }

    private static final class ColorSlider extends AbstractSlider {
        private final String label;
        private final IntConsumer onChange;

        private ColorSlider(int x, int y, int width, int height, String label, int initialValue,
                            IntConsumer onChange) {
            super(x, y, width, height, StringTextComponent.EMPTY, initialValue / 255.0D);
            this.label = label;
            this.onChange = onChange;
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            this.setMessage(new StringTextComponent(this.label + ": " + this.getIntValue()));
        }

        @Override
        protected void applyValue() {
            this.onChange.accept(this.getIntValue());
        }

        private int getIntValue() {
            return (int) Math.round(this.value * 255.0D);
        }
    }
}
