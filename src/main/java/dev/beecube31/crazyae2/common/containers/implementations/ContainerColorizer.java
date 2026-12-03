package dev.beecube31.crazyae2.common.containers.implementations;

import appeng.api.implementations.guiobjects.IGuiItemObject;
import dev.beecube31.crazyae2.common.containers.CrazyAEBaseContainer;
import dev.beecube31.crazyae2.core.builder.CrazyContainerTypeBuilder;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * Container backing the colorizer item. The actual settings live in the
 * client config, so this container only carries the item host and keeps the
 * GUI lifecycle consistent with the other CrazyAE screens.
 */
public class ContainerColorizer extends CrazyAEBaseContainer {
    public static final ContainerType<ContainerColorizer> TYPE = CrazyContainerTypeBuilder
            .<ContainerColorizer, IGuiItemObject>create(ContainerColorizer::new, IGuiItemObject.class)
            .withContainerTitle(host -> new TranslationTextComponent("gui.crazyae.colorizer"))
            .build("colorizer");

    public ContainerColorizer(ContainerType<ContainerColorizer> type, int id, PlayerInventory playerInventory,
                              IGuiItemObject host) {
        super(type, id, playerInventory, host);
    }
}
