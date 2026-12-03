package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import appeng.container.SlotSemantic;
import com.mojang.blaze3d.matrix.MatrixStack;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerQuantumCPUCraftingBlocks;
import dev.beecube31.crazyae2.common.networking.CrazyNetworkHandler;
import dev.beecube31.crazyae2.common.networking.packets.PacketSwitchGuis;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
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
 * Crafting-unit view of the quantum CPU: 18 co-processor slots and 18
 * crafting-storage slots. The back button returns to the pattern page.
 */
public class GuiQuantumCPUCraftingBlocks extends CrazyAEBaseScreen<ContainerQuantumCPUCraftingBlocks> {
    private static final ResourceLocation ACCELERATOR_SPRITE =
            new ResourceLocation("crazyae", "textures/guis/sprites/crafting_accelerator.png");
    private static final ResourceLocation STORAGE_SPRITE =
            new ResourceLocation("crazyae", "textures/guis/sprites/crafting_storage.png");

    private static final int SLOT_LEFT = 62;
    private static final int ACCELERATOR_TOP = 12;
    private static final int STORAGE_TOP = 68;

    public GuiQuantumCPUCraftingBlocks(ContainerQuantumCPUCraftingBlocks container,
                                       PlayerInventory playerInventory, ITextComponent title, ScreenStyle style) {
        super(container, playerInventory, title, style);
    }

    @Override
    protected void init() {
        super.init();

        this.addButton(new net.minecraft.client.gui.widget.button.Button(
                this.leftPos + 186, this.topPos + 4, 40, 16,
                new StringTextComponent("Back"), button -> this.returnToPatterns()));

        int index = 0;
        for (final Slot slot : this.getMenu().getSlots(SlotSemantic.MACHINE_INPUT)) {
            slot.x = SLOT_LEFT + (index % 6) * 18;
            slot.y = ACCELERATOR_TOP + (index / 6) * 19;
            index++;
        }

        index = 0;
        for (final Slot slot : this.getMenu().getSlots(SlotSemantic.STORAGE)) {
            slot.x = SLOT_LEFT + (index % 6) * 18;
            slot.y = STORAGE_TOP + (index / 6) * 19;
            index++;
        }
    }

    private void returnToPatterns() {
        CrazyNetworkHandler.getChannel().sendToServer(
                new PacketSwitchGuis(Containers.QUANTUM_CPU.get()));
    }

    @Override
    public void drawFG(@Nonnull MatrixStack matrixStack, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(matrixStack, offsetX, offsetY, mouseX, mouseY);

        this.minecraft.getTextureManager().bind(ACCELERATOR_SPRITE);
        this.blit(matrixStack, 14, 10, 40, 40, 0.0F, 0.0F, 1024, 1024, 1024, 1024);
        this.minecraft.getTextureManager().bind(STORAGE_SPRITE);
        this.blit(matrixStack, 14, 66, 40, 40, 0.0F, 0.0F, 1024, 1024, 1024, 1024);

        final ITextComponent threads = new TranslationTextComponent("gui.crazyae.combiner.threads")
                .append(new StringTextComponent(" " + this.getMenu().threads))
                .withStyle(TextFormatting.GRAY);
        final ITextComponent storage = new TranslationTextComponent("gui.crazyae.combiner.storage")
                .append(new StringTextComponent(" " + this.getMenu().storageBytes))
                .withStyle(TextFormatting.GRAY);

        this.font.draw(matrixStack, threads, 62.0F, 4.0F, 0x404040);
        this.font.draw(matrixStack, storage, 62.0F, 60.0F, 0x404040);
    }
}
