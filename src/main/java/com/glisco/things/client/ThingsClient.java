package com.glisco.things.client;

import com.glisco.things.Things;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import top.theillusivec4.curios.api.client.ICurioRenderer;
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
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import com.mojang.blaze3d.platform.InputConstants;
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

@EventBusSubscriber(modid = Things.MOD_ID, value = Dist.CLIENT)
public final class ThingsClient {

    public static final KeyMapping.Category THINGS_CATEGORY = KeyMapping.Category.register(Things.id("things"));

    public static final KeyMapping PLACE_ITEM =
            new KeyMapping(keybindId("place_item"), InputConstants.KEY_J, THINGS_CATEGORY);

    public static final KeyMapping OPEN_ENDER_CHEST =
            new KeyMapping(keybindId("openenderchest"), InputConstants.KEY_G, THINGS_CATEGORY);

    public static final KeyMapping TOGGLE_SOCKS_JUMP_BOOST =
            new KeyMapping(keybindId("toggle_socks_jump_boost"), InputConstants.KEY_CAPSLOCK, THINGS_CATEGORY);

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


        ICurioRenderer.register(Items.APPLE, AppleTrinket.Renderer::new);

        ICurioRenderer.register(ThingsItems.ENCHANTED_WAX_GLAND, com.glisco.things.items.trinkets.EnchantedWaxGlandItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.ENDER_POUCH, com.glisco.things.items.trinkets.EnderPouchItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.HADES_CRYSTAL, com.glisco.things.items.trinkets.HadesCrystalItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.LUCK_OF_THE_IRISH, com.glisco.things.items.trinkets.LuckOfTheIrishItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.MONOCLE, com.glisco.things.items.trinkets.MonocleItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.MOSS_NECKLACE, com.glisco.things.items.trinkets.MossNecklaceItem.Renderer::new);
        ICurioRenderer.register(ThingsItems.AGGLOMERATION, AgglomerationItem.Renderer::new);




        net.neoforged.fml.ModList.get().getModContainerById(Things.MOD_ID).orElseThrow()
                .registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                        (container, parent) -> new ThingsConfigScreen(parent));

        NeoForge.EVENT_BUS.addListener(ThingsClient::onTick);
        NeoForge.EVENT_BUS.addListener(ThingsClient::scrollHands);
        NeoForge.EVENT_BUS.addListener(ThingsClient::onScroll);
    }

    @SubscribeEvent
    public static void registerModelProperties(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(Things.id("displacement_tome_pages"), DisplacementTomePages.CODEC);
    }

    private record DisplacementTomePages() implements RangeSelectItemModelProperty {
        private static final MapCodec<DisplacementTomePages> CODEC = MapCodec.unit(new DisplacementTomePages());

        @Override
        public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
            return DisplacementTomeItem.pageModel(stack);
        }

        @Override
        public MapCodec<DisplacementTomePages> type() { return CODEC; }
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
            ThingsNetwork.sendToServer(new ThingsNetwork.PlaceItemPacket(blockResult));
        }

        while (OPEN_ENDER_CHEST.consumeClick()) {
            if (!ThingsEquipment.equipped(client.player, ThingsItems.ENDER_POUCH)) break;
            ThingsNetwork.sendToServer(new ThingsNetwork.OpenEnderChestPacket());
        }

        while (TOGGLE_SOCKS_JUMP_BOOST.consumeClick()) {
            if (!ThingsEquipment.equipped(client.player, ThingsItems.SOCKS)) break;
            ThingsNetwork.sendToServer(new ThingsNetwork.ToggleSocksJumpBoostPacket());
        }
    }


    private static void scrollHands(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event) {
        var player = Minecraft.getInstance().player;
        if (player == null || event.getScrollDeltaY() == 0 || !player.isSecondaryUseActive()) return;
        var main = player.getMainHandItem();
        var off = player.getOffhandItem();
        boolean mainHand = main.is(ThingsItems.AGGLOMERATION) && main.has(AgglomerationItem.CONTENTS);
        if (!mainHand && !(off.is(ThingsItems.AGGLOMERATION) && off.has(AgglomerationItem.CONTENTS))) return;
        ThingsNetwork.sendToServer(new AgglomerationItem.ScrollHandStackTrinket(mainHand));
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
                || !slotStack.has(AgglomerationItem.CONTENTS)) {
            return;
        }

        int slotId = slot.index;
        boolean fromPlayerInv = screen instanceof CreativeModeInventoryScreen
                && slot.container instanceof Inventory && slot.getContainerSlot() < 9;
        if (slot instanceof CreativeSlotAccessor creativeSlot) {
            slotId = creativeSlot.things$getSlot().index;
        }
        ThingsNetwork.sendToServer(new AgglomerationItem.ScrollStackFromSlotTrinket(
                fromPlayerInv, fromPlayerInv ? slot.getContainerSlot() : slotId));
        event.setCanceled(true);
    }

    private static String keybindId(String name) {
        return "key." + Things.MOD_ID + "." + name;
    }

    public static void updateTome(net.minecraft.world.item.ItemStack stack) {
        if (net.minecraft.client.Minecraft.getInstance().gui.screen() instanceof DisplacementTomeScreen screen) {
            screen.getMenu().setBook(stack);
            screen.refresh();
        }
    }
}
