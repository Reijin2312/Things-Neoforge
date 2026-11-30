package com.glisco.things.items;

import com.glisco.things.Things;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.function.Function;
import java.util.LinkedHashMap;
import java.util.Map;
import com.glisco.things.items.generic.*;
import com.glisco.things.items.trinkets.*;
import com.glisco.things.mixin.access.ItemAccessor;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

@SuppressWarnings("unused")
public class ThingsItems {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item THINGS_ALMANAC = register("things_almanac", properties -> new AlmanacItem(properties.stacksTo(1)));

    public static final Item RECALL_POTION = register("recall_potion", RecallPotionItem::new);
    public static final Item CONTAINER_KEY = register("container_key", ContainerKeyItem::new);
    public static final Item BATER_WUCKET = register("bater_wucket", BaterWucketItem::new);
    public static final Item BEMPTY_UCKET = register("bempty_ucket", BemptyUcketItem::new);
    public static final Item ENDER_POUCH = register("ender_pouch", EnderPouchItem::new);
    public static final Item MONOCLE = register("monocle", MonocleItem::new);
    public static final Item MOSS_NECKLACE = register("moss_necklace", MossNecklaceItem::new);
    public static final Item PLACEBO = register("placebo", PlaceboItem::new);
    public static final Item DISPLACEMENT_TOME = register("displacement_tome", DisplacementTomeItem::new);
    public static final Item DISPLACEMENT_PAGE = register("displacement_page", properties -> new Item(properties.stacksTo(8)));
    public static final Item MINING_GLOVES = register("mining_gloves", MiningGlovesItem::new);
    public static final Item RIOT_GAUNTLET = register("riot_gauntlet", RiotGauntletItem::new);
    public static final Item INFERNAL_SCEPTER = register("infernal_scepter", InfernalScepterItem::new);
    public static final Item HADES_CRYSTAL = register("hades_crystal", HadesCrystalItem::new);
    public static final Item ENCHANTED_WAX_GLAND = register("enchanted_wax_gland", EnchantedWaxGlandItem::new);
    public static final Item ITEM_MAGNET = register("item_magnet", ItemMagnetItem::new);
    public static final Item RABBIT_FOOT_CHARM = register("rabbit_foot_charm", RabbitFootCharmItem::new);
    public static final Item LUCK_OF_THE_IRISH = register("luck_of_the_irish", LuckOfTheIrishItem::new);
    public static final Item HARDENING_CATALYST = register("hardening_catalyst", HardeningCatalystItem::new);
    public static final Item SOCKS = register("socks", SocksItem::new);
    public static final Item ARM_EXTENDER = register("arm_extender", ArmExtenderItem::new);
    public static final Item SHOCK_ABSORBER = register("shock_absorber", ShockAbsorberItem::new);
    public static final Item BROKEN_WATCH = register("broken_watch", BrokenWatchItem::new);

    public static final Item EMPTY_AGGLOMERATION = register("empty_agglomeration", EmptyAgglomerationItem::new);
    public static final Item AGGLOMERATION = register("agglomeration", AgglomerationItem::new);

    public static final Item GLEAMING_POWDER = register("gleaming_powder", GleamingItem::new);
    public static final Item GLEAMING_COMPOUND = register("gleaming_compound", GleamingItem::new);

    private static Item register(String name, Function<Item.Properties, Item> factory) {
        Item item = factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Things.id(name))));
        ITEMS.put(name, item);
        return item;
    }

    public static Map<String, Item> entries() {
        return ITEMS;
    }

    public static void setup() {
        CuriosApi.registerCurio(Items.APPLE, new AppleTrinket());

        BaterWucketItem.registerCauldronBehavior();
        BemptyUcketItem.registerCauldronBehavior();
        ((ItemAccessor) BATER_WUCKET).things$setRecipeRemainder(new net.minecraft.world.item.ItemStackTemplate(BATER_WUCKET));
        ((ItemAccessor) Items.POTION).things$setRecipeRemainder(new net.minecraft.world.item.ItemStackTemplate(Items.GLASS_BOTTLE));
    }

    private static final class GleamingItem extends Item {
        public GleamingItem(Item.Properties properties) {
            super(properties.rarity(Rarity.UNCOMMON));
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
            tooltip.accept(Component.translatable("text.things.crafting_component").withStyle(ChatFormatting.GRAY));
        }
    }

    private static final class HardeningCatalystItem extends ItemWithExtendableTooltip {
        public HardeningCatalystItem(Item.Properties properties) {
            super(properties.stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }
    }

    private static final class EmptyAgglomerationItem extends ItemWithExtendableTooltip {
        public EmptyAgglomerationItem(Item.Properties properties) {
            super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
        }
    }
}
