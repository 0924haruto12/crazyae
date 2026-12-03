package dev.beecube31.crazyae2.common.containers;

import appeng.container.AEBaseContainer;
import appeng.container.SlotSemantic;
import appeng.container.slot.AppEngSlot;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraftforge.items.IItemHandler;

/**
 * Shared base class for CrazyAE containers. It keeps the standard player
 * inventory/upgrade slot bootstrapping in one place so every CrazyAE machine
 * GUI uses the same layout semantics.
 */
public abstract class CrazyAEBaseContainer extends AEBaseContainer {
    protected CrazyAEBaseContainer(ContainerType<?> containerType, int id, PlayerInventory playerInventory, Object host) {
        super(containerType, id, playerInventory, host);
    }

    /**
     * Adds the standard player inventory + hotbar slots using AE2 slot
     * semantics so screen style JSON files can position them.
     */
    protected void setupPlayerInventory(PlayerInventory playerInventory) {
        this.createPlayerInventorySlots(playerInventory);
    }

    /**
     * Adds non-draggable upgrade slots backed by the given inventory.
     */
    protected void setupUpgrades(IItemHandler upgrades, int count) {
        for (int i = 0; i < count && i < upgrades.getSlots(); i++) {
            AppEngSlot slot = new AppEngSlot(upgrades, i);
            slot.setNotDraggable();
            this.addSlot(slot, SlotSemantic.UPGRADE);
        }
    }
}
