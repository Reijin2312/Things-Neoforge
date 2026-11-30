package com.glisco.things.client;

import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.items.trinkets.AppleTrinket;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.mixin.client.access.CreativeSlotAccessor;
import com.glisco.things.mixin.client.access.HandledScreenAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@Mod.EventBusSubscriber(modid = Things.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ThingsClient {
    public static final String THINGS_CATEGORY = "category.things.things";
    public static final KeyMapping PLACE_ITEM = key("place_item", GLFW.GLFW_KEY_J);
    public static final KeyMapping OPEN_ENDER_CHEST = key("openenderchest", GLFW.GLFW_KEY_G);
    public static final KeyMapping TOGGLE_SOCKS_JUMP_BOOST = key("toggle_socks_jump_boost", GLFW.GLFW_KEY_CAPS_LOCK);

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
    public static void setup(FMLClientSetupEvent event) {
        net.minecraftforge.fml.ModList.get().getModContainerById(Things.MOD_ID).orElseThrow()
                .registerExtensionPoint(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory((client, parent) -> new ThingsConfigScreen(parent)));
        event.enqueueWork(() -> {
            MenuScreens.register(Things.DISPLACEMENT_TOME_SCREEN_HANDLER, DisplacementTomeScreen::new);
            ItemProperties.register(ThingsItems.DISPLACEMENT_TOME, new ResourceLocation("pages"), new DisplacementTomeItem.PredicateProvider());
            ItemProperties.register(ThingsItems.SOCKS, new ResourceLocation("jumpy"),
                    (stack, world, entity, seed) -> LegacyItemData.getBoolean(stack, SocksItem.JUMPY_KEY) ? 1 : 0);
        });
        CuriosRendererRegistry.register(Items.APPLE, AppleTrinket.Renderer::new);
        registerRenderedTrinket(ThingsItems.ENCHANTED_WAX_GLAND);
        registerRenderedTrinket(ThingsItems.ENDER_POUCH);
        registerRenderedTrinket(ThingsItems.HADES_CRYSTAL);
        registerRenderedTrinket(ThingsItems.LUCK_OF_THE_IRISH);
        registerRenderedTrinket(ThingsItems.MONOCLE);
        registerRenderedTrinket(ThingsItems.MOSS_NECKLACE);
        registerRenderedTrinket(ThingsItems.AGGLOMERATION);

        MinecraftForge.EVENT_BUS.addListener(ThingsClient::tick);
        MinecraftForge.EVENT_BUS.addListener(ThingsClient::scrollInventory);
        MinecraftForge.EVENT_BUS.addListener(ThingsClient::scrollHands);
    }

    private static void tick(TickEvent.ClientTickEvent event) {
        var client = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || client.player == null) return;

        while (PLACE_ITEM.consumeClick()) {
            if (client.hitResult instanceof BlockHitResult hit) {
                ThingsNetwork.sendToServer(new ThingsNetwork.PlaceItemPacket(hit));
            }
        }
        while (OPEN_ENDER_CHEST.consumeClick()) {
            if (Things.hasTrinket(client.player, ThingsItems.ENDER_POUCH)) {
                ThingsNetwork.sendToServer(new ThingsNetwork.OpenEnderChestPacket());
            }
        }
        while (TOGGLE_SOCKS_JUMP_BOOST.consumeClick()) {
            if (Things.hasTrinket(client.player, ThingsItems.SOCKS)) {
                ThingsNetwork.sendToServer(new ThingsNetwork.ToggleSocksJumpBoostPacket());
            }
        }
    }

    private static void scrollInventory(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)
                || !Things.CONFIG.enableAgglomerationInvScrollSelection()) return;
        var slot = ((HandledScreenAccessor) screen).thing$getSlotAt(event.getMouseX(), event.getMouseY());
        if (slot == null || !hasSelectableTrinkets(slot.getItem())) return;
        boolean playerHotbar = screen instanceof CreativeModeInventoryScreen
                && slot.container instanceof Inventory && slot.getContainerSlot() < 9;
        int slotId = slot instanceof CreativeSlotAccessor wrapper ? wrapper.things$getSlot().index : slot.index;
        ThingsNetwork.sendToServer(new AgglomerationItem.ScrollStackFromSlotTrinket(playerHotbar,
                playerHotbar ? slot.getContainerSlot() : slotId));
        event.setCanceled(true);
    }

    private static void scrollHands(InputEvent.MouseScrollingEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isSecondaryUseActive()) return;
        boolean mainHand = hasSelectableTrinkets(player.getMainHandItem());
        if (!mainHand && !hasSelectableTrinkets(player.getOffhandItem())) return;
        ThingsNetwork.sendToServer(new AgglomerationItem.ScrollHandStackTrinket(mainHand));
        event.setCanceled(true);
    }

    private static boolean hasSelectableTrinkets(ItemStack stack) {
        return stack.is(ThingsItems.AGGLOMERATION) && LegacyItemData.has(stack, AgglomerationItem.ITEMS_KEY);
    }

    public static void updateTome(ItemStack stack) {
        if (Minecraft.getInstance().screen instanceof DisplacementTomeScreen screen) {
            screen.getMenu().setBook(stack);
            screen.refresh();
        }
    }

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.things." + name, code, THINGS_CATEGORY);
    }

    private static void registerRenderedTrinket(Item item) {
        CuriosRendererRegistry.register(item, () -> (ICurioRenderer) item);
    }
}
