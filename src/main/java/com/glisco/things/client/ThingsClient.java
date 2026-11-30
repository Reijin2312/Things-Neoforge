package com.glisco.things.client;

import io.wispforest.accessories.api.AccessoriesCapability;
import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.items.trinkets.AppleTrinket;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.mixin.client.access.CreativeSlotAccessor;
import com.glisco.things.mixin.client.access.HandledScreenAccessor;
import com.glisco.things.text.AgglomerationTooltipComponent;
import com.glisco.things.text.AgglomerationTooltipData;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import io.wispforest.accessories.api.components.AccessoriesDataComponents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import io.wispforest.owo.config.ui.ConfigScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = Things.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ThingsClient {

    public static final String THINGS_CATEGORY = "category." + Things.MOD_ID + "." + Things.MOD_ID;

    public static final KeyMapping PLACE_ITEM =
            new KeyMapping(keybindId("place_item"), GLFW.GLFW_KEY_J, THINGS_CATEGORY);

    public static final KeyMapping OPEN_ENDER_CHEST =
            new KeyMapping(keybindId("openenderchest"), GLFW.GLFW_KEY_G, THINGS_CATEGORY);

    public static final KeyMapping TOGGLE_SOCKS_JUMP_BOOST =
            new KeyMapping(keybindId("toggle_socks_jump_boost"), GLFW.GLFW_KEY_CAPS_LOCK, THINGS_CATEGORY);

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(PLACE_ITEM);
        event.register(OPEN_ENDER_CHEST);
        event.register(TOGGLE_SOCKS_JUMP_BOOST);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ThingsBlocks.PLACED_ITEM_BLOCK_ENTITY, PlacedItemBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Things.DISPLACEMENT_TOME_SCREEN_HANDLER, DisplacementTomeScreen::new);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ThingsClient::initialize);
    }

    private static void initialize() {

        ItemProperties.register(ThingsItems.DISPLACEMENT_TOME, ResourceLocation.withDefaultNamespace("pages"), new DisplacementTomeItem.PredicateProvider());
        ItemProperties.register(ThingsItems.SOCKS, ResourceLocation.withDefaultNamespace("jumpy"), (stack, world, entity, seed) -> stack.has(SocksItem.JUMPY_AND_ENABLED) ? 1 : 0);

        AccessoriesRendererRegistry.registerRenderer(Items.APPLE, AppleTrinket.Renderer::new);

        registerRenderedTrinket(ThingsItems.ENCHANTED_WAX_GLAND);
        registerRenderedTrinket(ThingsItems.ENDER_POUCH);
        registerRenderedTrinket(ThingsItems.HADES_CRYSTAL);
        registerRenderedTrinket(ThingsItems.LUCK_OF_THE_IRISH);
        registerRenderedTrinket(ThingsItems.MONOCLE);
        registerRenderedTrinket(ThingsItems.MOSS_NECKLACE);
        registerRenderedTrinket(ThingsItems.AGGLOMERATION);

        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.SOCKS);
        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.SHOCK_ABSORBER);
        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.RABBIT_FOOT_CHARM);

        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.ARM_EXTENDER);
        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.RIOT_GAUNTLET);
        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.MINING_GLOVES);

        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.BROKEN_WATCH);
        AccessoriesRendererRegistry.registerNoRenderer(ThingsItems.PLACEBO);

        ModList.get().getModContainerById(Things.MOD_ID).orElseThrow()
                .registerExtensionPoint(IConfigScreenFactory.class, (container, parent) -> ConfigScreen.create(Things.CONFIG, parent));
        NeoForge.EVENT_BUS.addListener(ThingsClient::onTick);
        NeoForge.EVENT_BUS.addListener(ThingsClient::scrollHands);
        NeoForge.EVENT_BUS.addListener(ThingsClient::onScroll);
    }

    @SubscribeEvent
    public static void registerTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(AgglomerationTooltipData.class, AgglomerationTooltipComponent::new);
    }

    private static void onTick(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        if (client.player == null) return;
        while (PLACE_ITEM.consumeClick()) {
            if (!(client.hitResult instanceof BlockHitResult blockResult)) break;
            ThingsNetwork.CHANNEL.clientHandle().send(new ThingsNetwork.PlaceItemPacket(blockResult));
        }

        while (OPEN_ENDER_CHEST.consumeClick()) {
            var capability = AccessoriesCapability.get(client.player);

            if (capability == null || !capability.isEquipped(ThingsItems.ENDER_POUCH)) break;
            ThingsNetwork.CHANNEL.clientHandle().send(new ThingsNetwork.OpenEnderChestPacket());
        }

        while (TOGGLE_SOCKS_JUMP_BOOST.consumeClick()) {
            var capability = AccessoriesCapability.get(client.player);

            if (capability == null || !capability.isEquipped(ThingsItems.SOCKS)) break;
            ThingsNetwork.CHANNEL.clientHandle().send(new ThingsNetwork.ToggleSocksJumpBoostPacket());
        }
    }


    private static void scrollHands(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getScrollDeltaY() == 0 || !player.isSecondaryUseActive()) return;
        var main = player.getMainHandItem();
        var off = player.getOffhandItem();
        boolean mainHand = main.is(ThingsItems.AGGLOMERATION) && main.has(AccessoriesDataComponents.NESTED_ACCESSORIES);
        if (!mainHand && !(off.is(ThingsItems.AGGLOMERATION) && off.has(AccessoriesDataComponents.NESTED_ACCESSORIES))) return;
        ThingsNetwork.CHANNEL.clientHandle().send(new AgglomerationItem.ScrollHandStackTrinket(mainHand));
        event.setCanceled(true);
    }

    private static void onScroll(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || !Things.CONFIG.enableAgglomerationInvScrollSelection()) {
            return;
        }

        var slot = ((HandledScreenAccessor) screen).thing$getSlotAt(event.getMouseX(), event.getMouseY());
        if (slot == null) return;

        var slotStack = slot.getItem();
        if (!(slotStack.getItem() instanceof AgglomerationItem)
                || !slotStack.has(AccessoriesDataComponents.NESTED_ACCESSORIES)) {
            return;
        }

        int slotId = slot.index;
        boolean fromPlayerInv = screen instanceof CreativeModeInventoryScreen
                && slot.container instanceof Inventory && slot.getContainerSlot() < 9;
        if (slot instanceof CreativeSlotAccessor creativeSlot) {
            slotId = creativeSlot.things$getSlot().index;
        }
        ThingsNetwork.CHANNEL.clientHandle().send(new AgglomerationItem.ScrollStackFromSlotTrinket(
                fromPlayerInv, fromPlayerInv ? slot.getContainerSlot() : slotId));
        event.setCanceled(true);
    }

    private static String keybindId(String name) {
        return "key." + Things.MOD_ID + "." + name;
    }

    private static void registerRenderedTrinket(Item trinket) {
        AccessoriesRendererRegistry.registerRenderer(trinket, () -> (AccessoryRenderer) trinket);
    }
}
