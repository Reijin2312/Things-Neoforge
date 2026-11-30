package com.glisco.things;

import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.enchantments.RetributionEnchantment;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.misc.*;
import com.glisco.things.mixin.access.CriteriaTriggersAccessor;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import java.util.Set;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

@Mod(Things.MOD_ID)
public class Things {

    public static final String MOD_ID = "things";

    public static final ThingsConfig CONFIG = ThingsConfig.createAndLoad();

    public static final Enchantment RETRIBUTION = new RetributionEnchantment();
    public static final MobEffect MOMENTUM = new MomentumStatusEffect();

    public static final AnAmazinglyExpensiveMistakeCriterion AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION = new AnAmazinglyExpensiveMistakeCriterion();


    public static final MenuType<DisplacementTomeScreenHandler> DISPLACEMENT_TOME_SCREEN_HANDLER = new MenuType<>(DisplacementTomeScreenHandler::new, FeatureFlags.DEFAULT_FLAGS);


    public static final TagKey<Item> HARDENING_CATALYST_BLACKLIST = TagKey.create(Registries.ITEM, id("hardening_catalyst_blacklist"));
    public static final TagKey<Item> AGGLOMERATION_BLACKLIST = TagKey.create(Registries.ITEM, id("agglomeration_blacklist"));
    public static final TagKey<Item> DISPLACEMENT_TOME_FUELS = TagKey.create(Registries.ITEM, id("displacement_tome_fuels"));


    public Things() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.addListener(this::register);
        bus.addListener(this::setup);
        if (Boolean.getBoolean("owo.debug")) {
            MinecraftForge.EVENT_BUS.addListener(this::registerDebugCommands);
        }
        ThingsNetwork.init();
    }

    private void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> ThingsBlocks.BLOCKS.forEach((name, block) -> helper.register(id(name), block)));
        event.register(Registries.ITEM, helper -> {
            ThingsItems.ITEMS.forEach((name, item) -> helper.register(id(name), item));
            ThingsBlocks.ITEMS.forEach((name, item) -> helper.register(id(name), item));
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, id("placed_item"), () -> ThingsBlocks.PLACED_ITEM_BLOCK_ENTITY);
        event.register(Registries.ENCHANTMENT, id("retribution"), () -> RETRIBUTION);
        event.register(Registries.MOB_EFFECT, id("momentum"), () -> MOMENTUM);
        event.register(Registries.MENU, id("displacement_tome"), () -> DISPLACEMENT_TOME_SCREEN_HANDLER);
        event.register(Registries.RECIPE_TYPE, id("sock_upgrade_crafting"), () -> SockUpgradeRecipe.Type.INSTANCE);
        event.register(Registries.RECIPE_SERIALIZER, id("sock_upgrade_crafting"), () -> SockUpgradeRecipe.Serializer.INSTANCE);
        event.register(Registries.RECIPE_TYPE, id("jumpy_sock_crafting"), () -> JumpySocksRecipe.Type.INSTANCE);
        event.register(Registries.RECIPE_SERIALIZER, id("jumpy_sock_crafting"), () -> JumpySocksRecipe.Serializer.INSTANCE);
        event.register(Registries.RECIPE_SERIALIZER, id("agglomerate"), () -> AgglomerateRecipe.Serializer.INSTANCE);
        event.register(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, id("gleaming_ore"), () -> GleamingOreModifier.CODEC);
        event.register(Registries.CREATIVE_MODE_TAB, id("things"), () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.things.things"))
                .icon(() -> ThingsItems.BATER_WUCKET.getDefaultInstance())
                .displayItems((parameters, output) -> {
                    ThingsItems.ITEMS.values().forEach(output::accept);
                    ThingsBlocks.ITEMS.values().forEach(output::accept);
                })
                .build());
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CriteriaTriggersAccessor.things$register(AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION);
            CraftingHelper.register(AgglomerationCondition.SERIALIZER);
            ThingsItems.setup();
        });
    }

    private void registerDebugCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal("things:set_walk_speed_modifier")
                .requires(source -> source.hasPermission(2))
                .then(argument("speed", FloatArgumentType.floatArg()).executes(context -> {
                    sockData(context.getSource().getPlayerOrException())
                            .setModifier(FloatArgumentType.getFloat(context, "speed"));
                    return 0;
                })));
    }

    public static SockDataComponent sockData(Player player) {
        return ((SockDataComponent.Holder) player).things$sockData();
    }

    public static boolean isShield(ItemStack stack) {
        return stack.canPerformAction(ToolActions.SHIELD_BLOCK);
    }

    public static Set<Item> brokenWatchRecipe() {
        return Set.of(Items.LEATHER, Items.CLOCK, ThingsItems.GLEAMING_COMPOUND);
    }

    public static boolean hasTrinket(LivingEntity entity, Item trinket) {
        return ThingsEquipment.equipped(entity, trinket);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
