package dev.beecube31.crazyae2.core.builder;

import appeng.api.config.SecurityPermissions;
import appeng.api.implementations.guiobjects.IGuiItem;
import appeng.api.implementations.guiobjects.IGuiItemObject;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.container.AEBaseContainer;
import appeng.container.ContainerLocator;
import appeng.container.ContainerOpener;
import appeng.core.AELog;
import appeng.helpers.ICustomNameObject;
import appeng.util.Platform;
import com.google.common.base.Preconditions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.SimpleNamedContainerProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.fml.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * CrazyAE's own variant of AE2's {@code ContainerTypeBuilder}.
 *
 * <p>The AE2 builder hard-codes the {@code appliedenergistics2} registry
 * namespace. CrazyAE's containers must be registered under the {@code crazyae}
 * namespace, so this builder mirrors AE2's host lookup/opening behaviour while
 * keeping the registry name and {@link ContainerOpener} hookup local.</p>
 */
public final class CrazyContainerTypeBuilder<C extends AEBaseContainer, I> {
    private final Class<I> hostInterface;
    private final ContainerFactory<C, I> factory;
    private Function<I, ITextComponent> containerTitleStrategy = this::getDefaultContainerTitle;
    @Nullable
    private SecurityPermissions requiredPermission;
    @Nullable
    private InitialDataSerializer<I> initialDataSerializer;
    @Nullable
    private InitialDataDeserializer<C, I> initialDataDeserializer;
    private ContainerType<C> containerType;

    private CrazyContainerTypeBuilder(Class<I> hostInterface, TypedContainerFactory<C, I> typedFactory) {
        this.hostInterface = hostInterface;
        this.factory = (windowId, playerInv, accessObj) -> typedFactory.create(this.containerType, windowId, playerInv, accessObj);
    }

    public static <C extends AEBaseContainer, I> CrazyContainerTypeBuilder<C, I> create(TypedContainerFactory<C, I> factory,
                                                                                       Class<I> hostInterface) {
        return new CrazyContainerTypeBuilder<>(hostInterface, factory);
    }

    public CrazyContainerTypeBuilder<C, I> requirePermission(SecurityPermissions permission) {
        this.requiredPermission = permission;
        return this;
    }

    public CrazyContainerTypeBuilder<C, I> withContainerTitle(Function<I, ITextComponent> strategy) {
        this.containerTitleStrategy = strategy;
        return this;
    }

    public CrazyContainerTypeBuilder<C, I> withInitialData(InitialDataSerializer<I> serializer,
                                                           InitialDataDeserializer<C, I> deserializer) {
        this.initialDataSerializer = serializer;
        this.initialDataDeserializer = deserializer;
        return this;
    }

    private C fromNetwork(int windowId, PlayerInventory inv, PacketBuffer packetBuf) {
        I host = this.getHostFromLocator(inv.player, ContainerLocator.read(packetBuf));
        if (host == null) {
            return null;
        }

        C container = this.factory.create(windowId, inv, host);
        if (this.initialDataDeserializer != null) {
            this.initialDataDeserializer.deserializeInitialData(host, container, packetBuf);
        }
        return container;
    }

    private boolean open(PlayerEntity player, ContainerLocator locator) {
        if (!(player instanceof ServerPlayerEntity)) {
            return false;
        }

        I accessInterface = this.getHostFromLocator(player, locator);
        if (accessInterface == null) {
            return false;
        }
        if (!this.checkPermission(player, accessInterface)) {
            return false;
        }

        ITextComponent title = this.containerTitleStrategy.apply(accessInterface);
        INamedContainerProvider provider = new SimpleNamedContainerProvider((windowId, playerInv, unused) -> {
            C container = this.factory.create(windowId, playerInv, accessInterface);
            container.setLocator(locator);
            return container;
        }, title);

        NetworkHooks.openGui((ServerPlayerEntity) player, provider, buffer -> {
            locator.write(buffer);
            if (this.initialDataSerializer != null) {
                this.initialDataSerializer.serializeInitialData(accessInterface, buffer);
            }
        });
        return true;
    }

    private I getHostFromLocator(PlayerEntity player, ContainerLocator locator) {
        if (locator.hasItemIndex()) {
            return this.getHostFromPlayerInventory(player, locator);
        }

        if (!locator.hasBlockPos()) {
            return null;
        }

        TileEntity tileEntity = player.level.getBlockEntity(locator.getBlockPos());
        if (this.hostInterface.isInstance(tileEntity)) {
            return this.hostInterface.cast(tileEntity);
        }

        if (!locator.hasSide()) {
            return null;
        }

        if (tileEntity instanceof IPartHost) {
            IPart part = ((IPartHost) tileEntity).getPart(locator.getSide());
            if (part == null) {
                return null;
            }
            if (this.hostInterface.isInstance(part)) {
                return this.hostInterface.cast(part);
            }
            AELog.debug("Trying to open a container @ %s for a %s, but the container requires %s",
                    locator, part.getClass(), this.hostInterface);
        }
        return null;
    }

    private I getHostFromPlayerInventory(PlayerEntity player, ContainerLocator locator) {
        ItemStack stack = player.inventory.getItem(locator.getItemIndex());
        if (stack.isEmpty()) {
            AELog.debug("Cannot open container for player %s since the item in slot %d is gone",
                    player, locator.getItemIndex());
            return null;
        }

        if (stack.getItem() instanceof IGuiItem) {
            BlockPos pos = locator.hasBlockPos() ? locator.getBlockPos() : null;
            IGuiItemObject guiObject = ((IGuiItem) stack.getItem())
                    .getGuiObject(stack, locator.getItemIndex(), player.level, pos);
            if (this.hostInterface.isInstance(guiObject)) {
                return this.hostInterface.cast(guiObject);
            }
        }
        return null;
    }

    public ContainerType<C> build(String id) {
        Preconditions.checkState(this.containerType == null, "build was already called");
        this.containerType = IForgeContainerType.create(this::fromNetwork);
        // The registry name is assigned by the DeferredRegister entry. Setting it here
        // as well makes Forge reject the duplicate name at registration time.
        ContainerOpener.addOpener(this.containerType, this::open);
        return this.containerType;
    }

    private boolean checkPermission(PlayerEntity player, Object accessInterface) {
        return this.requiredPermission == null
                || Platform.checkPermissions(player, accessInterface, this.requiredPermission, true);
    }

    private ITextComponent getDefaultContainerTitle(I accessInterface) {
        if (accessInterface instanceof ICustomNameObject) {
            ICustomNameObject customNameObject = (ICustomNameObject) accessInterface;
            if (customNameObject.hasCustomInventoryName()) {
                return customNameObject.getCustomInventoryName();
            }
        }
        return StringTextComponent.EMPTY;
    }

    @FunctionalInterface
    public interface ContainerFactory<C, I> {
        C create(int windowId, PlayerInventory playerInv, I host);
    }

    @FunctionalInterface
    public interface TypedContainerFactory<C extends Container, I> {
        C create(ContainerType<C> type, int windowId, PlayerInventory playerInv, I host);
    }

    @FunctionalInterface
    public interface InitialDataDeserializer<C, I> {
        void deserializeInitialData(I host, C container, PacketBuffer buffer);
    }

    @FunctionalInterface
    public interface InitialDataSerializer<I> {
        void serializeInitialData(I host, PacketBuffer buffer);
    }
}
