package dev.beecube31.crazyae2.common.tile.misc;

import appeng.api.config.CondenserOutput;
import appeng.api.config.Settings;
import appeng.api.definitions.IMaterials;
import appeng.api.implementations.items.IStorageComponent;
import appeng.api.storage.channels.IFluidStorageChannel;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.core.Api;
import appeng.tile.AEBaseInvTileEntity;
import appeng.tile.inventory.AppEngInternalInventory;
import appeng.util.ConfigManager;
import appeng.util.IConfigManagerHost;
import appeng.util.inv.InvOperation;
import appeng.util.inv.WrapperChainedItemHandler;
import appeng.util.inv.WrapperFilteredItemHandler;
import appeng.util.inv.filter.AEItemFilters;
import dev.beecube31.crazyae2.common.registration.definitions.TileEntities;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Improved condenser: void items and fluids for matter balls or singularities.
 * Compared to AE2's condenser it has 25 input slots, 4 output slots and a
 * larger internal buffer driven by the installed storage component.
 */
public class TileImprovedCondenser extends AEBaseInvTileEntity implements IConfigManagerHost, IConfigurableObject {
    public static final int BYTE_MULTIPLIER = 8;
    public static final int INPUT_SLOTS = 25;
    public static final int OUTPUT_SLOTS = 4;

    private final ConfigManager cm = new ConfigManager(this);
    private final AppEngInternalInventory outputSlot = new AppEngInternalInventory(this, OUTPUT_SLOTS);
    private final AppEngInternalInventory storageSlot = new AppEngInternalInventory(this, 1, 1);
    private final IItemHandler inputSlot = new CondenseItemHandler();
    private final IFluidHandler fluidHandler = new FluidHandler();
    private final IItemHandler externalInv = new WrapperChainedItemHandler(this.inputSlot,
            new WrapperFilteredItemHandler(this.outputSlot, AEItemFilters.EXTRACT_ONLY));
    private final IItemHandler combinedInv = new WrapperChainedItemHandler(this.inputSlot, this.outputSlot,
            this.storageSlot);
    private double storedPower = 0.0D;

    public TileImprovedCondenser() {
        super(TileEntities.IMPROVED_CONDENSER.get());
        this.cm.registerSetting(Settings.CONDENSER_OUTPUT, CondenserOutput.TRASH);
    }

    @Nonnull
    @Override
    public CompoundNBT save(@Nonnull CompoundNBT data) {
        super.save(data);
        this.cm.writeToNBT(data);
        data.putDouble("storedPower", this.storedPower);
        return data;
    }

    @Override
    public void load(@Nonnull BlockState state, @Nonnull CompoundNBT data) {
        super.load(state, data);
        this.cm.readFromNBT(data);
        this.storedPower = data.getDouble("storedPower");
    }

    public double getStorage() {
        ItemStack stack = this.storageSlot.getStackInSlot(0);
        if (!stack.isEmpty() && stack.getItem() instanceof IStorageComponent) {
            IStorageComponent component = (IStorageComponent) stack.getItem();
            if (component.isStorageComponent(stack)) {
                return (double) component.getBytes(stack) * BYTE_MULTIPLIER;
            }
        }
        return 0.0D;
    }

    public void addPower(double rawPower) {
        this.setStoredPower(Math.max(0.0D, Math.min(this.getStorage(), this.storedPower + rawPower)));
        this.fillOutput();
    }

    private void fillOutput() {
        double required = this.getRequiredPower();
        ItemStack output = this.getOutput();
        if (required <= 0.0D || output.isEmpty()) {
            return;
        }

        int guard = 0;
        while (required <= this.storedPower && guard++ < 1024) {
            ItemStack leftover = this.insertOutput(output.copy(), false);
            if (!leftover.isEmpty()) {
                break;
            }
            this.setStoredPower(this.storedPower - required);
        }
    }

    private ItemStack insertOutput(ItemStack stack, boolean simulate) {
        ItemStack remaining = stack;
        for (int i = 0; i < this.outputSlot.getSlots() && !remaining.isEmpty(); i++) {
            remaining = this.outputSlot.insertItem(i, remaining, simulate);
        }
        return remaining;
    }

    private ItemStack getOutput() {
        IMaterials materials = Api.instance().definitions().materials();
        CondenserOutput mode = (CondenserOutput) this.cm.getSetting(Settings.CONDENSER_OUTPUT);
        switch (mode) {
            case MATTER_BALLS:
                return materials.matterBall().maybeStack(1).orElse(ItemStack.EMPTY);
            case SINGULARITY:
                return materials.singularity().maybeStack(1).orElse(ItemStack.EMPTY);
            case TRASH:
            default:
                return ItemStack.EMPTY;
        }
    }

    public double getRequiredPower() {
        return ((CondenserOutput) this.cm.getSetting(Settings.CONDENSER_OUTPUT)).requiredPower;
    }

    public double getStoredPower() {
        return this.storedPower;
    }

    private void setStoredPower(double value) {
        if (this.storedPower != value) {
            this.storedPower = value;
            this.saveChanges();
        }
    }

    @Nonnull
    @Override
    public IItemHandler getInternalInventory() {
        return this.combinedInv;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation mc, ItemStack removed, ItemStack added) {
        if (inv == this.storageSlot) {
            this.addPower(0.0D);
        }
        this.saveChanges();
    }

    @Override
    public void updateSetting(IConfigManager manager, Settings settingName, Enum<?> newValue) {
        this.addPower(0.0D);
        this.saveChanges();
    }

    @Nonnull
    @Override
    public IConfigManager getConfigManager() {
        return this.cm;
    }

    @Nonnull
    @Override
    public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction facing) {
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) {
            return LazyOptional.of(() -> this.externalInv).cast();
        }
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) {
            return LazyOptional.of(() -> this.fluidHandler).cast();
        }
        return super.getCapability(capability, facing);
    }

    private class CondenseItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return INPUT_SLOTS;
        }

        @Nonnull
        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Nonnull
        @Override
        public ItemStack insertItem(int slot, @Nonnull ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (!simulate) {
                TileImprovedCondenser.this.addPower(stack.getCount());
            }
            return ItemStack.EMPTY;
        }

        @Nonnull
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return true;
        }
    }

    private class FluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Nonnull
        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? 1000 : 0;
        }

        @Override
        public boolean isFluidValid(int tank, @Nonnull FluidStack stack) {
            return tank == 0 && !stack.isEmpty();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }

            if (action.execute()) {
                IFluidStorageChannel channel = Api.instance().storage()
                        .getStorageChannel(IFluidStorageChannel.class);
                TileImprovedCondenser.this.addPower(resource.getAmount() / (double) channel.transferFactor());
            }
            return resource.getAmount();
        }

        @Nonnull
        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Nonnull
        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
