package dev.beecube31.crazyae2.common.tile.trashcans;

import appeng.api.config.Actionable;
import appeng.api.networking.energy.IEnergyGrid;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.storage.IMEMonitor;
import appeng.api.storage.channels.IFluidStorageChannel;
import appeng.api.storage.data.IAEFluidStack;
import appeng.core.Api;
import appeng.fluids.util.AEFluidInventory;
import appeng.fluids.util.IAEFluidInventory;
import appeng.fluids.util.IAEFluidTank;
import appeng.util.Platform;
import dev.beecube31.crazyae2.common.enums.TrashcanType;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;

/**
 * Voids fluids that match its ghost filter from the ME network.
 */
public class TileTrashcanFluids extends TileTrashcanBase implements IAEFluidInventory {
    private final AEFluidInventory config = new AEFluidInventory(this, CONFIG_SLOTS, 1);

    public TileTrashcanFluids() {
        super(TileEntities.TRASHCAN_FLUIDS.get(), TrashcanType.FLUIDS);
    }

    public IAEFluidTank getConfig() {
        return this.config;
    }

    /**
     * The item inventory of this device is its upgrade inventory. The fluid
     * filter is stored separately.
     */
    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.upgrades;
    }

    @Override
    public boolean hasWork() {
        for (int i = 0; i < this.config.getSlots(); i++) {
            if (this.config.getFluidInSlot(i) != null) {
                return true;
            }
        }
        return false;
    }

    @Nonnull
    @Override
    protected TickRateModulation doVoidWork(int ticksSinceLastCall) {
        try {
            final IEnergyGrid energy = this.getProxy().getEnergy();
            final IFluidStorageChannel channel = Api.instance().storage().getStorageChannel(IFluidStorageChannel.class);
            final IMEMonitor<IAEFluidStack> monitor = this.getProxy().getStorage().getInventory(channel);
            final long budgetPerFilter = (long) this.getOperationsPerTick() * 1000L * Math.max(1, ticksSinceLastCall);
            boolean worked = false;

            for (int i = 0; i < this.config.getSlots(); i++) {
                final IAEFluidStack filter = this.config.getFluidInSlot(i);
                if (filter == null) {
                    continue;
                }

                final IAEFluidStack request = filter.copy();
                request.setStackSize(budgetPerFilter);
                if (Platform.poweredExtraction(energy, monitor, request, this.actionSource, Actionable.MODULATE) != null) {
                    worked = true;
                }
            }

            return worked ? TickRateModulation.URGENT : TickRateModulation.SLOWER;
        } catch (Exception ignored) {
            return TickRateModulation.SLOWER;
        }
    }

    @Override
    public void onFluidInventoryChanged(IAEFluidTank inventory, int slot) {
        this.alertTickManager();
    }

    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.config.writeToNBT(data, "config");
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.config.readFromNBT(data, "config");
    }

    @Override
    public void onReady() {
        super.onReady();
        this.alertTickManager();
    }
}
