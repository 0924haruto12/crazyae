package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import com.mojang.blaze3d.matrix.MatrixStack;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerCraftingUnitsCombiner;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * GUI for the crafting units combiner. AE2 8.4.7's slot grid layouts max out at
 * nine columns, so the two 6x2 groups are positioned manually in {@link #init()}.
 */
public class GuiCraftingUnitsCombiner extends CrazyAEBaseScreen<ContainerCraftingUnitsCombiner> {
    private static final ResourceLocation ACCELERATOR_SPRITE =
            new ResourceLocation("crazyae", "textures/guis/sprites/crafting_accelerator.png");
    private static final ResourceLocation STORAGE_SPRITE =
            new ResourceLocation("crazyae", "textures/guis/sprites/crafting_storage.png");

    private static final int SLOT_LEFT = 62;
    private static final int ACCELERATOR_TOP = 12;
    private static final int STORAGE_TOP = 68;

    public GuiCraftingUnitsCombiner(ContainerCraftingUnitsCombiner container, PlayerInventory playerInventory,
                                    ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);
    }

    @Override
    protected void init() {
        super.init();

        int index = 0;
        for (Slot slot : this.getMenu().getSlots(appeng.container.SlotSemantic.MACHINE_INPUT)) {
            slot.x = SLOT_LEFT + (index % 6) * 18;
            slot.y = ACCELERATOR_TOP + (index / 6) * 19;
            index++;
        }

        index = 0;
        for (Slot slot : this.getMenu().getSlots(appeng.container.SlotSemantic.STORAGE)) {
            slot.x = SLOT_LEFT + (index % 6) * 18;
            slot.y = STORAGE_TOP + (index / 6) * 19;
            index++;
        }
    }

    @Override
    public void drawFG(@Nonnull MatrixStack matrixStack, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(matrixStack, offsetX, offsetY, mouseX, mouseY);

        this.minecraft.getTextureManager().bind(ACCELERATOR_SPRITE);
        this.blit(matrixStack, 14, 10, 40, 40, 0.0F, 0.0F, 1024, 1024, 1024, 1024);
        this.minecraft.getTextureManager().bind(STORAGE_SPRITE);
        this.blit(matrixStack, 14, 66, 40, 40, 0.0F, 0.0F, 1024, 1024, 1024, 1024);

        final ITextComponent threads = new TranslationTextComponent("gui.crazyae.combiner.threads")
                .append(new StringTextComponent(" " + formatCount(this.getMenu().threads)))
                .withStyle(TextFormatting.GRAY);
        final ITextComponent storage = new TranslationTextComponent("gui.crazyae.combiner.storage")
                .append(new StringTextComponent(" " + formatBytes(this.getMenu().storageBytes)))
                .withStyle(TextFormatting.GRAY);

        this.font.draw(matrixStack, threads, 62.0F, 4.0F, 0x404040);
        this.font.draw(matrixStack, storage, 62.0F, 60.0F, 0x404040);
    }

    private static String formatBytes(long bytes) {
        if (bytes >= 1L << 40) {
            return String.format("%.1f TB", bytes / (double) (1L << 40));
        }
        if (bytes >= 1L << 30) {
            return String.format("%.1f GB", bytes / (double) (1L << 30));
        }
        if (bytes >= 1L << 20) {
            return String.format("%.1f MB", bytes / (double) (1L << 20));
        }
        if (bytes >= 1L << 10) {
            return String.format("%.1f KB", bytes / (double) (1L << 10));
        }
        return bytes + " B";
    }

    private static String formatCount(int value) {
        return Integer.toString(value);
    }
}
