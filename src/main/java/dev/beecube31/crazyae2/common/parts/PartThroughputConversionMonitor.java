package dev.beecube31.crazyae2.common.parts;

import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.storage.data.IAEItemStack;
import appeng.client.render.TesrRenderHelper;
import appeng.items.tools.NetworkToolItem;
import appeng.parts.reporting.ConversionMonitorPart;
import com.mojang.blaze3d.matrix.MatrixStack;
import dev.beecube31.crazyae2.common.util.ThroughputTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.Hand;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import java.io.IOException;

/**
 * Storage monitor that additionally displays the change rate of the monitored
 * item. The unit can be cycled with AE2's network tool.
 */
public class PartThroughputConversionMonitor extends ConversionMonitorPart implements IGridTickable {
    private final ThroughputTracker tracker = new ThroughputTracker();
    private IAEItemStack lastDisplayed;

    public PartThroughputConversionMonitor(ItemStack is) {
        super(is);
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(20, 20, false, false);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        IAEItemStack displayed = this.getDisplayed();
        if (displayed == null) {
            this.tracker.reset();
            this.lastDisplayed = null;
            return TickRateModulation.SAME;
        }

        if (this.lastDisplayed == null || !displayed.isSameType(this.lastDisplayed)) {
            this.tracker.reset();
            this.lastDisplayed = displayed.copy();
        }

        if (this.tracker.sample(displayed.getStackSize(), ticksSinceLastCall)) {
            this.getHost().markForUpdate();
        }

        return TickRateModulation.SAME;
    }

    @Override
    public boolean onPartActivate(PlayerEntity player, Hand hand, Vector3d pos) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof NetworkToolItem) {
            if (!this.isRemote()) {
                ThroughputTracker.Unit unit = this.tracker.cycleUnit();
                this.getHost().markForUpdate();
                this.getHost().markForSave();
                player.displayClientMessage(new TranslationTextComponent(unit.getTranslationKey()), true);
            }
            return true;
        }

        return super.onPartActivate(player, hand, pos);
    }

    @Override
    public void writeToStream(PacketBuffer data) throws IOException {
        super.writeToStream(data);
        this.tracker.write(data);
    }

    @Override
    public boolean readFromStream(PacketBuffer data) throws IOException {
        boolean redraw = super.readFromStream(data);
        boolean changed = this.tracker.read(data);
        return redraw || changed;
    }

    @Override
    public void writeToNBT(CompoundNBT data) {
        super.writeToNBT(data);
        this.tracker.save(data);
    }

    @Override
    public void readFromNBT(CompoundNBT data) {
        super.readFromNBT(data);
        this.tracker.load(data);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void renderDynamic(float partialTicks, MatrixStack matrixStack, IRenderTypeBuffer buffers,
                              int combinedLightIn, int combinedOverlayIn) {
        IAEItemStack displayed = this.getDisplayed();
        if (!this.isActive() || displayed == null) {
            return;
        }

        matrixStack.pushPose();
        matrixStack.translate(0.5, 0.5, 0.5);
        TesrRenderHelper.rotateToFace(matrixStack, this.getSide().getFacing(), this.getSpin());
        matrixStack.translate(0, 0.05, 0.5);

        matrixStack.pushPose();
        matrixStack.translate(0, 0.07, 0);
        TesrRenderHelper.renderItem2d(matrixStack, buffers, displayed.getDefinition(), 0.36F, 15728880,
                combinedOverlayIn);
        matrixStack.popPose();

        renderLine(matrixStack, buffers, ThroughputTracker.formatAmount(displayed), -0.15F, 1.0F / 62.0F, 0xFFFFFF);
        renderLine(matrixStack, buffers, this.tracker.formatRate(), -0.27F, 1.0F / 70.0F, this.tracker.rateColor());

        matrixStack.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    private static void renderLine(MatrixStack matrixStack, IRenderTypeBuffer buffers, String text, float y,
                                   float scale, int color) {
        FontRenderer font = Minecraft.getInstance().font;
        int width = font.width(text);

        matrixStack.pushPose();
        matrixStack.translate(0.0, y, 0.02F);
        matrixStack.scale(scale * 0.5F, -scale * 0.5F, scale * 0.5F);
        matrixStack.translate(-0.5F * width, 0.0, 0.5);
        font.drawInBatch(text, 0, 0, color, false, matrixStack.last().pose(), buffers, false, 0, 15728880);
        matrixStack.popPose();
    }
}
