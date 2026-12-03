package dev.beecube31.crazyae2.common.items.tools;

import appeng.api.implementations.guiobjects.IGuiItemObject;
import net.minecraft.item.ItemStack;

/**
 * Minimal GUI host object for item-backed CrazyAE GUIs (the colorizer).
 */
public class ColorizerObj implements IGuiItemObject {
    private final ItemStack stack;

    public ColorizerObj(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public ItemStack getItemStack() {
        return this.stack;
    }
}
