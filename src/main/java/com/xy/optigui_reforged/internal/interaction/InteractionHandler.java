package com.xy.optigui_reforged.internal.interaction;

import com.xy.optigui_reforged.interaction.Interaction;
import com.xy.optigui_reforged.internal.TextureReplacer;
import com.xy.optigui_reforged.mixin.accessor.AbstractSignEditScreenAccessor;
import com.xy.optigui_reforged.mixin.accessor.BookEditScreenAccessor;
import com.xy.optigui_reforged.mixin.accessor.BookViewScreenAccessor;
import com.xy.optigui_reforged.registry.ContainerDefaultGuiTextureRegistry;
import com.xy.optigui_reforged.util.InteractionUtil;
import com.xy.optigui_reforged.util.RegistryUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Records what the player interacted with right before a GUI opens, so the filters can match on it.
 * Registered on the Forge event bus by {@link com.xy.optigui_reforged.OptiGuiReforged}.
 */
public final class InteractionHandler {
    private InteractionHandler() {
    }

    // DROPPED: UseBlockCallback.EVENT.register(this)
    // DROPPED: UseEntityCallback.EVENT.register(this)
    // DROPPED: UseItemCallback.EVENT.register(this)
    // DROPPED: ScreenEvents.BEFORE_INIT.register(this)

    /**
     * Registers the book page listener. The Forge events are registered through {@code @SubscribeEvent}.
     */
    public static void initialize() {
        com.xy.optigui_reforged.interaction.IBeforeInteractionBeginCallback.register(InteractionHandler::onBeforeBegin);
    }

    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
        Level world = event.getLevel();
        if (!world.isClientSide()) return;

        Player player = event.getEntity();
        BlockHitResult hitResult = event.getHitVec();
        BlockPos pos = hitResult.getBlockPos();
        ResourceLocation container = RegistryUtil.getId(world.getBlockState(pos).getBlock());
        BlockEntity blockEntity = world.getBlockEntity(pos);

        if (blockEntity != null) {
            Interaction.prepare(container, player, world, event.getHand(), hitResult, null, blockEntity);
            return;
        }

        if (ContainerDefaultGuiTextureRegistry.contains(container)) {
            Interaction.prepare(container, player, world, event.getHand(), hitResult, null);
        }
    }

    @SubscribeEvent
    public static void onUseEntity(PlayerInteractEvent.EntityInteract event) {
        useEntity(event, event.getTarget(), null);
    }

    @SubscribeEvent
    public static void onUseEntityAt(PlayerInteractEvent.EntityInteractSpecific event) {
        EntityHitResult hitResult = Minecraft.getInstance().hitResult instanceof EntityHitResult entityHit
                && entityHit.getEntity() == event.getTarget() ? entityHit : null;
        useEntity(event, event.getTarget(), hitResult);
    }

    private static void useEntity(PlayerInteractEvent event, Entity entity, EntityHitResult hitResult) {
        Level world = event.getLevel();
        if (!world.isClientSide()) return;

        ResourceLocation container = RegistryUtil.getId(entity);
        Interaction.prepare(container, event.getEntity(), world, event.getHand(), hitResult, null, entity);
    }

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
        Level world = event.getLevel();
        if (!world.isClientSide()) return;

        ItemStack stack = event.getItemStack();
        if (stack.is(Items.WRITABLE_BOOK) || stack.is(Items.WRITTEN_BOOK)) {
            Interaction.prepare(
                    RegistryUtil.getId(stack.getItem()),
                    event.getEntity(),
                    world,
                    InteractionHand.MAIN_HAND,
                    null,
                    new BookExtraProperties(0, 0)
            );
            // BookExtraProperties will be updated later
        }
    }

    private static void onBeforeBegin(Screen screen) {
        if (screen instanceof BookEditScreen) {
            BookEditScreenAccessor book = (BookEditScreenAccessor) screen;
            tryUpdateBookProperties(book.optigui_reforged$getCurrentPage() + 1, book.optigui_reforged$getNumPages());
        } else if (screen instanceof BookViewScreen) {
            BookViewScreenAccessor book = (BookViewScreenAccessor) screen;
            tryUpdateBookProperties(book.optigui_reforged$getCurrentPage() + 1, book.optigui_reforged$getNumPages());
        }
    }

    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        TextureReplacer.setReplacingTextures(true);
    }

    @SubscribeEvent
    public static void afterRender(ScreenEvent.Render.Post event) {
        TextureReplacer.setReplacingTextures(false);
    }

    /**
     * Prepares the interaction for screens opened without a block, entity or item use: the player inventory and
     * hanging signs.
     */
    public static void interact(Player player, Level world, Screen currentScreen) {
        ResourceLocation container;
        if (currentScreen instanceof EffectRenderingInventoryScreen<?>) {
            container = new ResourceLocation("player");
        } else if (currentScreen instanceof HangingSignEditScreen) {
            BlockPos pos = ((AbstractSignEditScreenAccessor) currentScreen).optigui_reforged$getSign().getBlockPos();
            container = RegistryUtil.getId(world.getBlockState(pos).getBlock());
        } else {
            return;
        }

        Interaction.prepare(container, player, world, InteractionHand.MAIN_HAND, null, null);
    }

    /**
     * Stores the open book's page and page count on the interaction, if the interaction is a book.
     */
    public static void tryUpdateBookProperties(int currentPage, int pageCount) {
        Interaction.Data data = InteractionUtil.getInteractionData();
        if (data != null && data.extra() instanceof BookExtraProperties properties) {
            properties.currentPage = currentPage;
            properties.pageCount = pageCount;
            InteractionUtil.invalidateCachedReplacement();
        }
    }
}
