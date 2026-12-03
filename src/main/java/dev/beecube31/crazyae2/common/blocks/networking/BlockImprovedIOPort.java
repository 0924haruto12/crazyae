package dev.beecube31.crazyae2.common.blocks.networking;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileImprovedIOPort;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.BooleanProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Block for the high throughput IO port. The {@code powered} property swaps the
 * on/off textures depending on the ME network state.
 */
public class BlockImprovedIOPort extends AEBaseTileBlock<TileImprovedIOPort> {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public BlockImprovedIOPort() {
        super(AEBaseBlock.defaultProps(Material.METAL));
        this.setTileEntity(TileImprovedIOPort.class, TileImprovedIOPort::new);
        this.registerDefaultState(this.defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(@Nonnull StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected BlockState updateBlockStateFromTileEntity(BlockState currentState, TileImprovedIOPort te) {
        return currentState.setValue(POWERED, te.isActive());
    }

    @Override
    public void neighborChanged(@Nonnull BlockState state, @Nonnull World world, @Nonnull BlockPos pos,
                               @Nonnull Block block, @Nonnull BlockPos fromPos, boolean isMoving) {
        TileImprovedIOPort tile = this.getTileEntity(world, pos);
        if (tile != null) {
            tile.updateRedstoneState();
        }
    }

    @Nonnull
    @Override
    public ActionResultType onActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull PlayerEntity player,
                                        @Nonnull Hand hand, @Nullable ItemStack heldItem,
                                        @Nonnull BlockRayTraceResult hit) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            return ActionResultType.PASS;
        }

        TileImprovedIOPort tile = this.getTileEntity(world, pos);
        if (tile == null) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(Containers.IMPROVED_IO_PORT.get(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }
}
