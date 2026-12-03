package dev.beecube31.crazyae2.common.blocks.networking;

import appeng.api.util.IOrientable;
import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TilePerfectInterface;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Perfect interface block. Rotating it with a wrench cycles between all-sided
 * mode and the face the player clicked, exactly like AE2's interface.
 */
public class BlockPerfectInterface extends AEBaseTileBlock<TilePerfectInterface> {
    public BlockPerfectInterface() {
        super(AEBaseBlock.defaultProps(Material.METAL));
        this.setTileEntity(TilePerfectInterface.class, TilePerfectInterface::new);
    }

    @Override
    protected boolean hasCustomRotation() {
        return true;
    }

    @Override
    protected void customRotateBlock(IOrientable rotatable, Direction axis) {
        if (rotatable instanceof TilePerfectInterface) {
            ((TilePerfectInterface) rotatable).setSide(axis);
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

        TilePerfectInterface tile = this.getTileEntity(world, pos);
        if (tile == null) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(Containers.PERFECT_INTERFACE.get(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }

    @Override
    protected BlockState updateBlockStateFromTileEntity(BlockState currentState, TilePerfectInterface te) {
        return currentState;
    }
}
