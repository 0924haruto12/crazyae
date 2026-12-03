package dev.beecube31.crazyae2.common.blocks.trashcans;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanBase;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanEnergy;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanFluids;
import dev.beecube31.crazyae2.common.tile.trashcans.TileTrashcanItems;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

/**
 * Block for the item/fluid/energy trashcans. Right-clicking opens the shared
 * trashcan GUI.
 */
public class BlockTrashcan extends AEBaseTileBlock<TileTrashcanBase> {
    private final TrashcanType kind;

    public BlockTrashcan(TrashcanType kind) {
        super(AEBaseBlock.defaultProps(Material.METAL).strength(3.0F).noOcclusion());
        this.kind = kind;

        switch (kind) {
            case ITEMS:
                this.setTileEntity(TileTrashcanBase.class, TileTrashcanItems::new);
                break;
            case FLUIDS:
                this.setTileEntity(TileTrashcanBase.class, TileTrashcanFluids::new);
                break;
            case ENERGY:
            default:
                this.setTileEntity(TileTrashcanBase.class, TileTrashcanEnergy::new);
                break;
        }
    }

    public TrashcanType getKind() {
        return this.kind;
    }

    @Nonnull
    @Override
    public ActionResultType onActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull PlayerEntity player,
                                        @Nonnull Hand hand, @Nullable ItemStack heldItem,
                                        @Nonnull BlockRayTraceResult hit) {
        if (!world.isClientSide()) {
            Block block = world.getBlockState(pos).getBlock();
            if (block == this) {
                net.minecraft.tileentity.TileEntity tile = world.getBlockEntity(pos);
                if (tile instanceof TileTrashcanBase) {
                    CrazyContainerOpener.openTile(Containers.TRASHCAN.get(), player, tile);
                }
            }
        }
        return ActionResultType.sidedSuccess(world.isClientSide());
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nullable IBlockReader world,
                                @Nonnull List<ITextComponent> tooltip, @Nonnull ITooltipFlag flag) {
        super.appendHoverText(stack, world, tooltip, flag);
        tooltip.add(new TranslationTextComponent(this.kind.getTranslationKey() + ".desc")
                .withStyle(TextFormatting.GRAY));
    }
}
