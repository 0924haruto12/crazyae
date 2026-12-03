package dev.beecube31.crazyae2.common.parts;

import appeng.api.config.Actionable;
import appeng.api.config.Upgrades;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingLink;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartModel;
import appeng.api.storage.data.IAEItemStack;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.helpers.IPriorityHost;
import appeng.items.parts.PartModels;
import appeng.parts.BasicStatePart;
import appeng.parts.PartModel;
import appeng.tile.inventory.AppEngInternalAEInventory;
import appeng.tile.inventory.AppEngInternalInventory;
import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.common.interfaces.PerfectInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PerfectInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.Items;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nonnull;
import java.util.EnumSet;

/**
 * Cable part variant of the perfect interface.
 */
public class PartPerfectInterface extends BasicStatePart implements PerfectInterfaceHost, IGridTickable {
    @PartModels
    public static final ResourceLocation MODEL_BASE =
            new ResourceLocation(Tags.MODID, "part/perfect_interface_base");
    @PartModels
    public static final PartModel MODELS_OFF =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_off"));
    @PartModels
    public static final PartModel MODELS_ON =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_on"));
    @PartModels
    public static final PartModel MODELS_HAS_CHANNEL =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_has_channel"));

    private final PerfectInterfaceLogic logic;

    public PartPerfectInterface(ItemStack is) {
        super(is);
        this.logic = new PerfectInterfaceLogic(this);
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(5, 5, 12, 11, 11, 14);
    }

    @Override
    public float getCableConnectionLength(AECableType cable) {
        return 4.0F;
    }

    @Override
    public boolean onPartActivate(PlayerEntity player, Hand hand, Vector3d pos) {
        if (!this.isRemote()) {
            ContainerOpener.openContainer(Containers.PERFECT_INTERFACE.get(), player, ContainerLocator.forPart(this));
        }
        return true;
    }

    @Nonnull
    @Override
    public IPartModel getStaticModels() {
        if (this.isActive() && this.isPowered()) {
            return MODELS_HAS_CHANNEL;
        }
        return this.isPowered() ? MODELS_ON : MODELS_OFF;
    }

    // ------------------------------------------------------------------
    // Host contract
    // ------------------------------------------------------------------

    @Override
    public AppEngInternalAEInventory getConfig() {
        return this.logic.getConfig();
    }

    @Override
    public AppEngInternalInventory getStorage() {
        return this.logic.getStorage();
    }

    @Override
    public EnumSet<Direction> getTargets() {
        return EnumSet.of(this.getSide().getFacing());
    }

    @Override
    public TileEntity getTileEntity() {
        return this.getHost().getTile();
    }

    @Override
    public IItemHandler getInventoryByName(String name) {
        if ("config".equals(name)) {
            return this.logic.getConfig();
        }
        if ("upgrades".equals(name)) {
            return this.logic.getUpgrades();
        }
        return "storage".equals(name) ? this.logic.getStorage() : null;
    }

    @Override
    public void onChangeInventory(IItemHandler inv, int slot, appeng.util.inv.InvOperation op,
                                  ItemStack removed, ItemStack added) {
        this.logic.onChangeInventory();
    }

    @Override
    public int getInstalledUpgrades(Upgrades upgrade) {
        return this.logic.getInstalledUpgrades(upgrade);
    }

    @Override
    public IConfigManager getConfigManager() {
        return this.logic.getConfigManager();
    }

    @Override
    public void updateSetting(IConfigManager manager, appeng.api.config.Settings settingName, Enum<?> newValue) {
        if (this.logic.getInstalledUpgrades(Upgrades.CRAFTING) == 0) {
            this.logic.cancelCrafting();
        }
        this.saveChanges();
    }

    @Override
    public int getPriority() {
        return this.logic.getPriority();
    }

    @Override
    public void setPriority(int newValue) {
        this.logic.setPriority(newValue);
        this.saveChanges();
    }

    @Override
    public ItemStack getItemStackRepresentation() {
        return new ItemStack(Items.CABLE_PERFECT_INTERFACE.get());
    }

    @Override
    public ContainerType<?> getContainerType() {
        return Containers.PERFECT_INTERFACE.get();
    }

    @Override
    public com.google.common.collect.ImmutableSet<ICraftingLink> getRequestedJobs() {
        return this.logic.getRequestedJobs();
    }

    @Override
    public IAEItemStack injectCraftedItems(ICraftingLink link, IAEItemStack items, Actionable mode) {
        return this.logic.injectCraftedItems(link, items, mode);
    }

    @Override
    public void jobStateChange(ICraftingLink link) {
        this.logic.jobStateChange(link);
    }

    // ------------------------------------------------------------------
    // Ticking / persistence
    // ------------------------------------------------------------------

    @Nonnull
    @Override
    public TickingRequest getTickingRequest(@Nonnull IGridNode node) {
        return new TickingRequest(5, 120, false, true);
    }

    @Nonnull
    @Override
    public TickRateModulation tickingRequest(@Nonnull IGridNode node, int ticksSinceLastCall) {
        return this.logic.tick(ticksSinceLastCall);
    }

    @Override
    public void addToWorld() {
        super.addToWorld();
        this.logic.initialize();
    }

    @Override
    public void gridChanged() {
        this.logic.gridChanged();
    }

    @Override
    public void writeToNBT(CompoundNBT data) {
        super.writeToNBT(data);
        this.logic.save(data, true);
    }

    @Override
    public void readFromNBT(CompoundNBT data) {
        super.readFromNBT(data);
        this.logic.load(data, true);
    }

    @Override
    public void getDrops(java.util.List<ItemStack> drops, boolean wrenched) {
        super.getDrops(drops, wrenched);

        for (int i = 0; i < this.logic.getStorage().getSlots(); i++) {
            ItemStack stack = this.logic.getStorage().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        for (int i = 0; i < this.logic.getUpgrades().getSlots(); i++) {
            ItemStack stack = this.logic.getUpgrades().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        this.logic.addDrops(drops);
    }
}
