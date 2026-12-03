package dev.beecube31.crazyae2.common.blocks.solars;

import appeng.block.AEBaseTileBlock;
import dev.beecube31.crazyae2.common.tile.solars.TileEnergyPanelAdvanced;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ToolType;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import java.util.List;

public class BlockPanelAdvanced extends AEBaseTileBlock<TileEnergyPanelAdvanced> {
    public BlockPanelAdvanced() {
        super(AbstractBlock.Properties.of(Material.METAL).strength(6F, 12F)
                .harvestTool(ToolType.PICKAXE).harvestLevel(0));
        this.setTileEntity(TileEnergyPanelAdvanced.class, TileEnergyPanelAdvanced::new);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@Nonnull ItemStack stack, IBlockReader world, @Nonnull List<ITextComponent> tooltip,
                                @Nonnull ITooltipFlag flag) {
        tooltip.add(new StringTextComponent("Day: " + CrazyAEConfig.advancedSolarPanelGenPerTick + " AE/t"));
        tooltip.add(new StringTextComponent("Night: " + CrazyAEConfig.advancedSolarPanelGenPerTickNight + " AE/t"));
        tooltip.add(new StringTextComponent("Capacity: " + CrazyAEConfig.advancedSolarPanelCapacity + " AE"));
    }
}
