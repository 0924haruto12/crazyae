package dev.beecube31.crazyae2.common.blocks.networking;

import appeng.api.util.IOrientable;
import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TilePatternsInterface;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Patterns interface block. The {@code push_direction} property mirrors AE2's
 * pattern provider: it controls which neighbouring faces pushed patterns may
 * target.
 */
public class BlockPatternsInterface extends AEBaseTileBlock<TilePatternsInterface> {
    public static final EnumProperty<PushDirection> PUSH_DIRECTION =
            EnumProperty.create("push_direction", PushDirection.class);

    public BlockPatternsInterface() {
        super(AEBaseBlock.defaultProps(Material.METAL));
        this.setTileEntity(TilePatternsInterface.class, TilePatternsInterface::new);
        this.registerDefaultState(this.defaultBlockState().setValue(PUSH_DIRECTION, PushDirection.ALL));
    }

    @Override
    protected void createBlockStateDefinition(@Nonnull StateContainer.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PUSH_DIRECTION);
    }

    @Override
    protected BlockState updateBlockStateFromTileEntity(BlockState currentState, TilePatternsInterface te) {
        return currentState.setValue(PUSH_DIRECTION, te.getPushDirection());
    }

    @Override
    protected boolean hasCustomRotation() {
        return true;
    }

    @Override
    protected void customRotateBlock(IOrientable rotatable, Direction axis) {
        if (rotatable instanceof TilePatternsInterface) {
            ((TilePatternsInterface) rotatable).setPushDirection(axis);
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

        TilePatternsInterface tile = this.getTileEntity(world, pos);
        if (tile == null) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(Containers.PATTERNS_INTERFACE.get(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }

    public enum PushDirection implements IStringSerializable {
        ALL,
        DOWN,
        UP,
        NORTH,
        SOUTH,
        EAST,
        WEST;

        private static final PushDirection[] VALUES = values();

        @Nonnull
        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }

        @Nullable
        public Direction getFacing() {
            switch (this) {
                case DOWN:
                    return Direction.DOWN;
                case UP:
                    return Direction.UP;
                case NORTH:
                    return Direction.NORTH;
                case SOUTH:
                    return Direction.SOUTH;
                case EAST:
                    return Direction.EAST;
                case WEST:
                    return Direction.WEST;
                default:
                    return null;
            }
        }

        @Nonnull
        public static PushDirection fromFacing(Direction facing) {
            switch (facing) {
                case DOWN:
                    return DOWN;
                case UP:
                    return UP;
                case NORTH:
                    return NORTH;
                case SOUTH:
                    return SOUTH;
                case EAST:
                    return EAST;
                case WEST:
                    return WEST;
                default:
                    return ALL;
            }
        }

        @Nonnull
        public static PushDirection byIndex(int index) {
            if (index < 0 || index >= VALUES.length) {
                return ALL;
            }
            return VALUES[index];
        }
    }
}
