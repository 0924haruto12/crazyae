package dev.beecube31.crazyae2.common.blocks.crafting;

import appeng.block.AEBaseBlock;
import appeng.block.crafting.AbstractCraftingUnitBlock.CraftingUnitType;
import appeng.block.crafting.CraftingStorageBlock;
import appeng.tile.crafting.CraftingStorageTileEntity;
import appeng.util.InteractionUtil;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.tile.networking.TileCraftingUnitsCombiner;
import dev.beecube31.crazyae2.common.util.CrazyContainerOpener;
import net.minecraft.block.BlockState;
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
 * Crafting units combiner block. Uses a dummy AE2 storage type and carries the
 * real behaviour on {@link TileCraftingUnitsCombiner}. Right-clicking opens
 * the 12 accelerator + 12 storage slot GUI.
 */
public class BlockCraftingUnitsCombiner extends CraftingStorageBlock {

    public BlockCraftingUnitsCombiner() {
        super(AEBaseBlock.defaultProps(Material.METAL), CraftingUnitType.STORAGE_64K);
        this.setTileEntity(appeng.tile.crafting.CraftingStorageTileEntity.class, TileCraftingUnitsCombiner::new);
    }

    @Nonnull
    @Override
    public ActionResultType use(@Nonnull BlockState state, @Nonnull World world, @Nonnull BlockPos pos,
                                @Nonnull PlayerEntity player, @Nonnull Hand hand,
                                @Nonnull BlockRayTraceResult hit) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            return super.use(state, world, pos, player, hand, hit);
        }

        return this.openCombiner(world, pos, player);
    }

    @Nonnull
    @Override
    public ActionResultType onActivated(@Nonnull World world, @Nonnull BlockPos pos, @Nonnull PlayerEntity player,
                                        @Nonnull Hand hand, @Nullable ItemStack heldItem,
                                        @Nonnull BlockRayTraceResult hit) {
        if (InteractionUtil.isInAlternateUseMode(player)) {
            return ActionResultType.PASS;
        }

        return this.openCombiner(world, pos, player);
    }

    private ActionResultType openCombiner(World world, BlockPos pos, PlayerEntity player) {
        final CraftingStorageTileEntity tile = this.getTileEntity(world, pos);
        if (!(tile instanceof TileCraftingUnitsCombiner)) {
            return ActionResultType.PASS;
        }

        if (!world.isClientSide()) {
            CrazyContainerOpener.openTile(this.getContainerType(), player, tile);
        }

        return ActionResultType.sidedSuccess(world.isClientSide());
    }

    /**
     * The container opened when this block is right-clicked. Subclasses (for
     * example the quantum CPU) override this to expose their own GUI.
     */
    protected net.minecraft.inventory.container.ContainerType<?> getContainerType() {
        return Containers.CRAFTING_UNITS_COMBINER.get();
    }
}
