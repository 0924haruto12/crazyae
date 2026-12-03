package dev.beecube31.crazyae2.common.blocks.crafting;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.crafting.TileImprovedMAC;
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
 * Improved molecular assembler block. The {@code powered} property only swaps
 * the model/texture state, the jobs themselves live on the tile entity.
 */
public class BlockImprovedMAC extends AEBaseTileBlock<TileImprovedMAC> {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public BlockImprovedMAC() {
        super(AEBaseBlock.defaultProps(Material.METAL));
        this.setTileEntity(TileImprovedMAC.class, TileImprovedMAC::new);
        this.registerDefaultState(this.defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(@Nonnull StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected BlockState updateBlockStateFromTileEntity(BlockState currentState, TileImprovedMAC te) {
        return currentState.setValue(POWERED, te.isActive());
    }

    @Nonnull
    @Override
    public ActionResultType onActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull PlayerEntity player,
                                        @Nonnull Hand hand, @Nullable ItemStack heldItem,
                                        @Nonnull BlockRayTraceResult hit) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            return ActionResultType.PASS;
        }

        TileImprovedMAC tile = this.getTileEntity(world, pos);
        if (tile == null) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(Containers.IMPROVED_MAC.get(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }
}
