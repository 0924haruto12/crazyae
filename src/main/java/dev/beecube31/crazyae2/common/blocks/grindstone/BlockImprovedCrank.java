package dev.beecube31.crazyae2.common.blocks.grindstone;

import appeng.api.implementations.tiles.ICrankable;
import appeng.block.AEBaseTileBlock;
import dev.beecube31.crazyae2.common.tile.grindstone.TileImprovedCrank;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class BlockImprovedCrank extends AEBaseTileBlock<TileImprovedCrank> {
    private static final VoxelShape SHAPE = VoxelShapes.box(0.15, 0.15, 0.15, 0.85, 0.85, 0.85);

    public BlockImprovedCrank() {
        super(AbstractBlock.Properties.of(Material.WOOD).strength(1.0F, 3.0F)
                .harvestTool(ToolType.AXE).harvestLevel(0).noOcclusion());
        this.setTileEntity(TileImprovedCrank.class, TileImprovedCrank::new);
    }

    @Nonnull
    @Override
    public ActionResultType use(@Nonnull BlockState state, @Nonnull World world, @Nonnull BlockPos pos,
                                @Nonnull PlayerEntity player, @Nonnull Hand hand,
                                @Nonnull BlockRayTraceResult hit) {
        final TileEntity tile = world.getBlockEntity(pos);
        if (tile instanceof TileImprovedCrank) {
            ((TileImprovedCrank) tile).power();
        }
        return ActionResultType.sidedSuccess(world.isClientSide());
    }

    @Override
    public void setPlacedBy(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull BlockState state,
                            @Nullable LivingEntity placer, @Nonnull ItemStack stack) {
        final TileEntity tile = world.getBlockEntity(pos);
        if (tile instanceof TileImprovedCrank) {
            final Direction mount = this.findCrankable(world, pos);
            if (mount != null) {
                Direction forward = Direction.UP;
                if (mount == Direction.UP || mount == Direction.DOWN) {
                    forward = Direction.SOUTH;
                }
                ((TileImprovedCrank) tile).setOrientation(forward, mount.getOpposite());
            }
        }
    }

    @Override
    public void neighborChanged(@Nonnull BlockState state, @Nonnull World world, @Nonnull BlockPos pos,
                                @Nonnull Block block, @Nonnull BlockPos fromPos, boolean isMoving) {
        final TileEntity tile = world.getBlockEntity(pos);
        if (tile instanceof TileImprovedCrank) {
            if (!this.isCrankable(world, pos, ((TileImprovedCrank) tile).getUp().getOpposite())) {
                world.destroyBlock(pos, true);
            }
        } else {
            world.destroyBlock(pos, true);
        }
    }

    private Direction findCrankable(World world, BlockPos pos) {
        for (final Direction dir : Direction.values()) {
            if (this.isCrankable(world, pos, dir)) {
                return dir;
            }
        }
        return null;
    }

    private boolean isCrankable(World world, BlockPos pos, Direction offset) {
        final TileEntity tile = world.getBlockEntity(pos.relative(offset));
        return tile instanceof ICrankable && ((ICrankable) tile).canCrankAttach(offset.getOpposite());
    }

    @Nonnull
    @Override
    public VoxelShape getShape(@Nonnull BlockState state, @Nonnull IBlockReader world, @Nonnull BlockPos pos,
                               @Nonnull ISelectionContext context) {
        return SHAPE;
    }
}
