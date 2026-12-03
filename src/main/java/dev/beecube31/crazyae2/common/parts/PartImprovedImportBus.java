package dev.beecube31.crazyae2.common.parts;

import appeng.api.config.Upgrades;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartModel;
import appeng.core.settings.TickRates;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.items.parts.PartModels;
import appeng.parts.PartModel;
import appeng.parts.automation.ImportBusPart;
import appeng.util.inv.InvOperation;
import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.util.inv.CrazyUpgradeInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * High throughput import bus. It reuses AE2's import loop, but replaces the
 * upgrade inventory with one that also accepts CrazyAE's cards and scales the
 * per-operation item budget accordingly.
 */
public class PartImprovedImportBus extends ImportBusPart {
    @PartModels
    public static final ResourceLocation MODEL_BASE =
            new ResourceLocation(Tags.MODID, "part/improved_import_bus_base");
    @PartModels
    public static final IPartModel MODELS_OFF =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/import_bus_off"));
    @PartModels
    public static final IPartModel MODELS_ON =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/import_bus_on"));
    @PartModels
    public static final IPartModel MODELS_HAS_CHANNEL =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/import_bus_has_channel"));

    private final CrazyUpgradeInventory crazyUpgrades;

    public PartImprovedImportBus(ItemStack is) {
        super(is);
        this.crazyUpgrades = new CrazyUpgradeInventory(this, 5)
                .withMaxInstalled(Upgrades.CAPACITY, 2)
                .withMaxInstalled(Upgrades.SPEED, 4)
                .withMaxInstalled(Upgrades.REDSTONE, 1)
                .withMaxInstalled(Upgrades.FUZZY, 1)
                .withMaxInstalled(Upgrades.INVERTER, 1)
                .withMaxInstalled(Upgrades.CRAFTING, 0);
    }

    public CrazyUpgradeInventory getCrazyUpgrades() {
        return this.crazyUpgrades;
    }

    @Override
    protected int calculateItemsToSend() {
        return CrazyBusSpeed.operations(this.crazyUpgrades);
    }

    @Override
    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.crazyUpgrades.getInstalledUpgrades(upgrade);
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("upgrades".equals(name)) {
            return this.crazyUpgrades;
        }
        return super.getInventoryByName(name);
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, InvOperation op, ItemStack removed, ItemStack added) {
        super.onChangeInventory(inv, slot, op, removed, added);
        if (inv == this.crazyUpgrades) {
            this.upgradesChanged();
        }
    }

    @Override
    public boolean onPartActivate(PlayerEntity player, Hand hand, Vector3d pos) {
        if (!this.isRemote()) {
            ContainerOpener.openContainer(Containers.IO_BUS.get(), player, ContainerLocator.forPart(this));
        }
        return true;
    }

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(1, TickRates.ImportBus.getMax(), this.isSleeping(), false);
    }

    @Nonnull
    @Override
    public IPartModel getStaticModels() {
        if (this.isActive() && this.isPowered()) {
            return MODELS_HAS_CHANNEL;
        }
        return this.isPowered() ? MODELS_ON : MODELS_OFF;
    }

    @Override
    public void writeToNBT(CompoundNBT data) {
        super.writeToNBT(data);
        this.crazyUpgrades.writeToNBT(data, "crazy_upgrades");
    }

    @Override
    public void readFromNBT(CompoundNBT data) {
        super.readFromNBT(data);
        this.crazyUpgrades.readFromNBT(data, "crazy_upgrades");
    }

    @Override
    public void getDrops(List<ItemStack> drops, boolean wrenched) {
        super.getDrops(drops, wrenched);

        for (int i = 0; i < this.crazyUpgrades.getSlots(); i++) {
            ItemStack stack = this.crazyUpgrades.getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
