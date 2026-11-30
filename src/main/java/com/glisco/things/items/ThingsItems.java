package com.glisco.things.items;

import com.glisco.things.items.generic.*;
import com.glisco.things.items.trinkets.*;
import com.glisco.things.mixin.access.ItemAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

@SuppressWarnings("unused")
public class ThingsItems {
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final Item THINGS_ALMANAC = register("things_almanac", new AlmanacItem(new Item.Properties().stacksTo(1)));

    public static final Item RECALL_POTION = register("recall_potion", new RecallPotionItem());
    public static final Item CONTAINER_KEY = register("container_key", new ContainerKeyItem());
    public static final Item BATER_WUCKET = register("bater_wucket", new BaterWucketItem());
    public static final Item ENDER_POUCH = register("ender_pouch", new EnderPouchItem());
    public static final Item MONOCLE = register("monocle", new MonocleItem());
    public static final Item MOSS_NECKLACE = register("moss_necklace", new MossNecklaceItem());
    public static final Item PLACEBO = register("placebo", new PlaceboItem());
    public static final Item DISPLACEMENT_TOME = register("displacement_tome", new DisplacementTomeItem());
    public static final Item DISPLACEMENT_PAGE = register("displacement_page", new Item(new Item.Properties().stacksTo(8)));
    public static final Item MINING_GLOVES = register("mining_gloves", new MiningGlovesItem());
    public static final Item RIOT_GAUNTLET = register("riot_gauntlet", new RiotGauntletItem());
    public static final Item INFERNAL_SCEPTER = register("infernal_scepter", new InfernalScepterItem());
    public static final Item HADES_CRYSTAL = register("hades_crystal", new HadesCrystalItem());
    public static final Item ENCHANTED_WAX_GLAND = register("enchanted_wax_gland", new EnchantedWaxGlandItem());
    public static final Item ITEM_MAGNET = register("item_magnet", new ItemMagnetItem());
    public static final Item RABBIT_FOOT_CHARM = register("rabbit_foot_charm", new RabbitFootCharmItem());
    public static final Item LUCK_OF_THE_IRISH = register("luck_of_the_irish", new LuckOfTheIrishItem());
    public static final Item HARDENING_CATALYST = register("hardening_catalyst", new HardeningCatalystItem());
    public static final Item SOCKS = register("socks", new SocksItem());
    public static final Item ARM_EXTENDER = register("arm_extender", new ArmExtenderItem());
    public static final Item SHOCK_ABSORBER = register("shock_absorber", new ShockAbsorberItem());
    public static final Item BROKEN_WATCH = register("broken_watch", new BrokenWatchItem());

    public static final Item EMPTY_AGGLOMERATION = register("empty_agglomeration", new EmptyAgglomerationItem());
    public static final Item AGGLOMERATION = register("agglomeration", new AgglomerationItem());

    public static final Item GLEAMING_POWDER = register("gleaming_powder", new GleamingItem());
    public static final Item GLEAMING_COMPOUND = register("gleaming_compound", new GleamingItem());

    private static Item register(String name, Item item) {
        ITEMS.put(name, item);
        return item;
    }

    public static void setup() {
        top.theillusivec4.curios.api.CuriosApi.registerCurio(Items.APPLE, new AppleTrinket());

        BaterWucketItem.registerCauldronBehavior();
        ((ItemAccessor) BATER_WUCKET).things$setRecipeRemainder(BATER_WUCKET);
        ((ItemAccessor) Items.POTION).things$setRecipeRemainder(Items.GLASS_BOTTLE);
    }

    private static final class GleamingItem extends Item {
        public GleamingItem() {
            super(new Item.Properties().rarity(Rarity.UNCOMMON));
        }

        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
            tooltip.add(Component.translatable("text.things.crafting_component").withStyle(ChatFormatting.GRAY));
        }
    }

    private static final class HardeningCatalystItem extends ItemWithExtendableTooltip {
        public HardeningCatalystItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
        }

        @Override
        public boolean isFoil(ItemStack stack) {
            return true;
        }
    }

    private static final class EmptyAgglomerationItem extends ItemWithExtendableTooltip {
        public EmptyAgglomerationItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
        }
    }
}
