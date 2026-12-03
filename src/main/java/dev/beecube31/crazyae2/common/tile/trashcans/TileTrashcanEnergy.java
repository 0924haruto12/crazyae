package dev.beecube31.crazyae2.common.tile.trashcans;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.ticking.TickRateModulation;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import dev.beecube31.crazyae2.core.config.CrazyAEConfig;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;

/**
 * Voids excess AE energy from the network, keeping the grid below a sane
 * threshold. The amount voided per tick scales with the installed cards.
 */
public class TileTrashcanEnergy extends TileTrashcanBase {
    private static final double KEEP_FILL_RATIO = 0.75D;

    public TileTrashcanEnergy() {
        super(TileEntities.TRASHCAN_ENERGY.get(), TrashcanType.ENERGY);
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.upgrades;
    }

    @Override
    public boolean hasWork() {
        return true;
    }

    @Override
    protected int getBaseOperationsPerTick() {
        return CrazyAEConfig.trashcanEnergyBaseOperations;
    }

    @Nonnull
    @Override
    protected TickRateModulation doVoidWork(int ticksSinceLastCall) {
        try {
            final IEnergyGrid energy = this.getProxy().getEnergy();
            final double max = energy.getMaxStoredPower();
            final double stored = energy.getStoredPower();
            if (max <= 0 || stored <= 0) {
                return TickRateModulation.SLOWER;
            }

            final double keep = max * KEEP_FILL_RATIO;
            final double excess = stored - keep;
            if (excess <= 0) {
                return TickRateModulation.SLOWER;
            }

            final double toVoid = Math.min(excess, (double) this.getOperationsPerTick() * Math.max(1, ticksSinceLastCall));
            final double voided = energy.extractAEPower(toVoid, Actionable.MODULATE, PowerMultiplier.ONE);
            this.addCompletedOperations(voided);
            return voided > 0 ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
        } catch (Exception ignored) {
            return TickRateModulation.SLOWER;
        }
    }

    @Override
    public void onReady() {
        super.onReady();
        this.alertTickManager();
    }
}
