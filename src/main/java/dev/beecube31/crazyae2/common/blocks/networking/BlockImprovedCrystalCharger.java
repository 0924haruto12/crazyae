package dev.beecube31.crazyae2.common.blocks.networking;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseTileBlock;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileBigCrystalCharger;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.World;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Block for the improved / big crystal charger.
 */
public class BlockImprovedCrystalCharger extends AEBaseTileBlock<TileBigCrystalCharger> {
    public BlockImprovedCrystalCharger() {
        super(AEBaseBlock.defaultProps(Material.METAL));
        this.setTileEntity(TileBigCrystalCharger.class, TileBigCrystalCharger::new);
    }

    @Nonnull
    @Override
    public ActionResultType onActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull PlayerEntity player,
                                        @Nonnull Hand hand, @Nullable ItemStack heldItem,
                                        @Nonnull BlockRayTraceResult hit) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            return ActionResultType.PASS;
        }

        TileBigCrystalCharger tile = this.getTileEntity(world, pos);
        if (tile == null) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(Containers.IMPROVED_CRYSTAL_CHARGER.get(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }
}
