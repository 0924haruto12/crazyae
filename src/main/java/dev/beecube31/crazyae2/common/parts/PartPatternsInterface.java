package dev.beecube31.crazyae2.common.parts;

import appeng.api.config.Upgrades;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingPatternDetails;
import appeng.api.networking.crafting.ICraftingProviderHelper;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartModel;
import appeng.api.util.AECableType;
import appeng.api.util.IConfigManager;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.items.parts.PartModels;
import appeng.parts.BasicStatePart;
import appeng.parts.PartModel;
import appeng.tile.inventory.AppEngInternalInventory;
import dev.beecube31.crazyae2.Tags;
import dev.beecube31.crazyae2.common.interfaces.PatternsInterfaceHost;
import dev.beecube31.crazyae2.common.logic.PatternsInterfaceLogic;
import dev.beecube31.crazyae2.common.registration.definitions.Containers;
import dev.beecube31.crazyae2.common.registration.definitions.Items;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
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
import java.util.List;

/**
 * Cable part variant of the patterns interface.
 */
public class PartPatternsInterface extends BasicStatePart implements PatternsInterfaceHost, IGridTickable {
    @PartModels
    public static final ResourceLocation MODEL_BASE =
            new ResourceLocation(Tags.MODID, "part/patterns_interface_base");
    @PartModels
    public static final PartModel MODELS_OFF =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_off"));
    @PartModels
    public static final PartModel MODELS_ON =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_on"));
    @PartModels
    public static final PartModel MODELS_HAS_CHANNEL =
            new PartModel(MODEL_BASE, new ResourceLocation("appliedenergistics2", "part/interface_has_channel"));

    private final PatternsInterfaceLogic logic;

    public PartPatternsInterface(ItemStack is) {
        super(is);
        this.logic = new PatternsInterfaceLogic(this);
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
            ContainerOpener.openContainer(Containers.PATTERNS_INTERFACE.get(), player, ContainerLocator.forPart(this));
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
    public AppEngInternalInventory getPatterns() {
        return this.logic.getPatterns();
    }

    @Override
    public AppEngInternalInventory getReturnInv() {
        return this.logic.getReturnInv();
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
        if ("patterns".equals(name)) {
            return this.logic.getPatterns();
        }
        if ("upgrades".equals(name)) {
            return this.logic.getUpgrades();
        }
        return "returnInv".equals(name) ? this.logic.getReturnInv() : null;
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
        return new ItemStack(Items.CABLE_PATTERNS_INTERFACE.get());
    }

    @Override
    public ContainerType<?> getContainerType() {
        return Containers.PATTERNS_INTERFACE.get();
    }

    @Override
    public void provideCrafting(ICraftingProviderHelper helper) {
        this.logic.provideCrafting(helper);
    }

    @Override
    public boolean pushPattern(ICraftingPatternDetails details, CraftingInventory table) {
        return this.logic.pushPattern(details, table);
    }

    @Override
    public boolean isBusy() {
        return this.logic.isBusy();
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
        return this.logic.tickingRequest(node, ticksSinceLastCall);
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
    public void getDrops(List<ItemStack> drops, boolean wrenched) {
        super.getDrops(drops, wrenched);

        for (int i = 0; i < this.logic.getPatterns().getSlots(); i++) {
            ItemStack stack = this.logic.getPatterns().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }

        for (int i = 0; i < this.logic.getReturnInv().getSlots(); i++) {
            ItemStack stack = this.logic.getReturnInv().getStackInSlot(i);
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }
}
