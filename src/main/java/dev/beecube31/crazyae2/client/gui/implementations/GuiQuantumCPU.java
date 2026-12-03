package dev.beecube31.crazyae2.client.gui.implementations;

import appeng.client.gui.style.ScreenStyle;
import appeng.container.SlotSemantic;
import com.mojang.blaze3d.matrix.MatrixStack;
import dev.beecube31.crazyae2.client.gui.CrazyAEBaseScreen;
import dev.beecube31.crazyae2.common.containers.implementations.ContainerQuantumCPU;
import dev.beecube31.crazyae2.common.networking.CrazyNetworkHandler;
import dev.beecube31.crazyae2.common.networking.packets.PacketSwitchGuis;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.Slot;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * Paged quantum CPU pattern view. 1024 pattern slots are shown in pages of
 * 8x8; inactive pages are moved off-screen so the vanilla slot
 * hit-testing/render loop ignores them.
 */
public class GuiQuantumCPU extends CrazyAEBaseScreen<ContainerQuantumCPU> {
    private static final int GRID_LEFT = 17;
    private static final int GRID_TOP = 15;
    private static final int HIDDEN = -10000;

    private static int lastPage = 0;
    private int page;

    public GuiQuantumCPU(ContainerQuantumCPU container, PlayerInventory playerInventory, ITextComponent title,
                         ScreenStyle style) {
        super(container, playerInventory, title, style);
        this.page = Math.min(lastPage, ContainerQuantumCPU.PAGES - 1);
    }

    @Override
    protected void init() {
        super.init();

        this.addButton(new net.minecraft.client.gui.widget.button.Button(
                this.leftPos + 178, this.topPos + 4, 40, 16,
                new StringTextComponent("Blocks"), button -> this.openCraftingBlocks()));

        this.addButton(new net.minecraft.client.gui.widget.button.Button(
                this.leftPos + 8, this.topPos + 158, 20, 14,
                new StringTextComponent("<"), button -> this.setPage(this.page - 1)));

        this.addButton(new net.minecraft.client.gui.widget.button.Button(
                this.leftPos + 30, this.topPos + 158, 20, 14,
                new StringTextComponent(">"), button -> this.setPage(this.page + 1)));

        this.layoutPatternSlots();
    }

    private void openCraftingBlocks() {
        CrazyNetworkHandler.getChannel().sendToServer(
                new PacketSwitchGuis(Containers.QUANTUM_CPU_CRAFTING_BLOCKS.get()));
    }

    private void setPage(int newPage) {
        final int pages = ContainerQuantumCPU.PAGES;
        this.page = ((newPage % pages) + pages) % pages;
        lastPage = this.page;
        this.layoutPatternSlots();
    }

    private void layoutPatternSlots() {
        final List<Slot> slots = this.getMenu().getSlots(SlotSemantic.ENCODED_PATTERN);
        for (int i = 0; i < slots.size(); i++) {
            final Slot slot = slots.get(i);
            if (i / ContainerQuantumCPU.SLOTS_PER_PAGE == this.page) {
                final int local = i % ContainerQuantumCPU.SLOTS_PER_PAGE;
                slot.x = GRID_LEFT + (local % ContainerQuantumCPU.COLS) * 18;
                slot.y = GRID_TOP + (local / ContainerQuantumCPU.COLS) * 18;
            } else {
                slot.x = HIDDEN;
                slot.y = HIDDEN;
            }
        }
    }

    @Override
    public void drawFG(@Nonnull MatrixStack matrixStack, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(matrixStack, offsetX, offsetY, mouseX, mouseY);

        final String pageText = "Page " + (this.page + 1) + "/" + ContainerQuantumCPU.PAGES;
        this.font.draw(matrixStack, pageText, 8.0F, 5.0F, 0x404040);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        final double localX = mouseX - this.leftPos;
        final double localY = mouseY - this.topPos;
        if (delta != 0.0D
                && localX >= GRID_LEFT - 1
                && localX < GRID_LEFT + ContainerQuantumCPU.COLS * 18
                && localY >= GRID_TOP - 1
                && localY < GRID_TOP + ContainerQuantumCPU.ROWS * 18) {
            this.setPage(this.page + (delta > 0.0D ? -1 : 1));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }
}
