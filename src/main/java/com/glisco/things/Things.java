package com.glisco.things;

import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.items.generic.ItemMagnetItem;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.generic.ContainerKeyItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.misc.*;
import com.google.common.collect.ImmutableSet;
import com.mojang.brigadier.arguments.FloatArgumentType;
import io.wispforest.owo.Owo;
import io.wispforest.owo.particles.ClientParticles;
import io.wispforest.owo.particles.systems.ParticleSystem;
import io.wispforest.owo.particles.systems.ParticleSystemController;
import io.wispforest.owo.util.Maldenhagen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import com.glisco.things.items.generic.WucketFluidHandler;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import com.glisco.things.misc.AgglomerationContainsApple;
import net.neoforged.neoforge.registries.RegisterEvent;
import java.util.function.Supplier;
import java.util.function.Predicate;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

@Mod(Things.MOD_ID)
public final class Things {
    public static final String MOD_ID = "things";
    public static final ThingsConfig CONFIG = ThingsConfig.createAndLoad();
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);
    public static final Supplier<AttachmentType<SockDataComponent>> SOCK_DATA = ATTACHMENTS.register(
            "sock_data", () -> AttachmentType.serializable(holder -> new SockDataComponent((Player) holder)).build());

    public static final ResourceKey<Enchantment> RETRIBUTION = ResourceKey.create(Registries.ENCHANTMENT, id("retribution"));
    public static final MobEffect MOMENTUM = new MomentumStatusEffect();
    public static final AnAmazinglyExpensiveMistakeCriterion AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION = new AnAmazinglyExpensiveMistakeCriterion();
    public static final MenuType<DisplacementTomeScreenHandler> DISPLACEMENT_TOME_SCREEN_HANDLER =
            new MenuType<>(DisplacementTomeScreenHandler::new, FeatureFlags.DEFAULT_FLAGS);

    public static final TagKey<Item> HARDENING_CATALYST_BLACKLIST = TagKey.create(Registries.ITEM, id("hardening_catalyst_blacklist"));
    public static final TagKey<Item> AGGLOMERATION_BLACKLIST = TagKey.create(Registries.ITEM, id("agglomeration_blacklist"));
    public static final TagKey<Item> DISPLACEMENT_TOME_FUELS = TagKey.create(Registries.ITEM, id("displacement_tome_fuels"));
    public static final TagKey<Item> ENCHANTABLE_WITH_RETRIBUTION = TagKey.create(Registries.ITEM, id("enchantable/retribution"));

    private static final ParticleSystemController CONTROLLER = new ParticleSystemController(id("particles"));
    public static final ParticleSystem<Void> TOGGLE_JUMP_BOOST_PARTICLES = CONTROLLER.register(Void.class, (world, pos, data) -> {
        ClientParticles.setParticleCount(25);
        ClientParticles.spawnPrecise(ParticleTypes.WAX_OFF, world, pos.add(0, 1, 0), 1, 2, 1);
    });

    public Things(IEventBus bus) {
        ATTACHMENTS.register(bus);
        bus.addListener(this::register);
        bus.addListener(this::setup);
        bus.addListener(this::registerCapabilities);
        if (Owo.DEBUG) {
            NeoForge.EVENT_BUS.addListener(this::registerDebugCommands);
        }
        ThingsNetwork.init();
    }

    private void register(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
                helper -> helper.register(id("gleaming_ore"), GleamingOreModifier.CODEC));
        event.register(NeoForgeRegistries.Keys.CONDITION_CODECS,
                helper -> helper.register(id("agglomeration_enabled"), AgglomerationCondition.CODEC));
        event.register(Registries.BLOCK, helper -> ThingsBlocks.entries().forEach((name, block) -> helper.register(id(name), block)));
        event.register(Registries.ITEM, helper -> {
            ThingsItems.entries().forEach((name, item) -> helper.register(id(name), item));
            ThingsBlocks.blockItems().forEach((name, item) -> helper.register(id(name), item));
        });
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> helper.register(id("placed_item"), ThingsBlocks.PLACED_ITEM_BLOCK_ENTITY));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(id("things"), CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.things.things"))
                .icon(() -> ThingsItems.BATER_WUCKET.getDefaultInstance())
                .displayItems((parameters, output) -> {
                    ThingsItems.entries().values().forEach(output::accept);
                    ThingsBlocks.blockItems().values().forEach(output::accept);
                }).build()));
        event.register(Registries.RECIPE_TYPE, helper -> {
            helper.register(id("sock_upgrade_crafting"), SockUpgradeRecipe.Type.INSTANCE);
            helper.register(id("jumpy_sock_crafting"), JumpySocksRecipe.Type.INSTANCE);
        });
        event.register(Registries.RECIPE_SERIALIZER, helper -> {
            helper.register(id("sock_upgrade_crafting"), SockUpgradeRecipe.Serializer.INSTANCE);
            helper.register(id("jumpy_sock_crafting"), JumpySocksRecipe.Serializer.INSTANCE);
            helper.register(id("agglomerate"), AgglomerateRecipe.Serializer.INSTANCE);
        });
        event.register(Registries.MOB_EFFECT, helper -> helper.register(id("momentum"), MOMENTUM));
        event.register(Registries.MENU, helper -> helper.register(id("displacement_tome"), DISPLACEMENT_TOME_SCREEN_HANDLER));
        event.register(Registries.TRIGGER_TYPE, helper -> helper.register(id("an_amazingly_expensive_mistake"), AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION));
        event.register(Registries.ITEM_SUB_PREDICATE_TYPE,
                helper -> helper.register(id("agglomeration_contains_apple"), AgglomerationContainsApple.TYPE));
        event.register(Registries.DATA_COMPONENT_TYPE, helper -> {
            helper.register(id("agglomeration_selected_stack"), AgglomerationItem.SelectedStackComponent.COMPONENT_TYPE);
            helper.register(id("container_key_lock"), ContainerKeyItem.LOCK);
            helper.register(id("displacement_tome_fuel"), DisplacementTomeItem.FUEL);
            helper.register(id("displacement_tome_targets"), DisplacementTomeItem.TARGETS);
            helper.register(id("item_magnet_charge"), ItemMagnetItem.CHARGE);
            helper.register(id("jumpy_and_enabled"), SocksItem.JUMPY_AND_ENABLED);
            helper.register(id("socks_speed"), SocksItem.SPEED);
        });
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(ThingsItems::setup);
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> new WucketFluidHandler(stack, true), ThingsItems.BATER_WUCKET);
        event.registerItem(Capabilities.FluidHandler.ITEM,
                (stack, context) -> new WucketFluidHandler(stack, false), ThingsItems.BEMPTY_UCKET);
    }

    private void registerDebugCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(literal("things:set_walk_speed_modifier")
                .then(argument("speed", FloatArgumentType.floatArg()).executes(context -> {
                    sockData(context.getSource().getPlayerOrException())
                            .setModifier(FloatArgumentType.getFloat(context, "speed"));
                    return 0;
                })));
    }

    public static SockDataComponent sockData(Player player) {
        return player.getData(SOCK_DATA);
    }

    public static Set<Item> brokenWatchRecipe() {
        return Set.of(Items.LEATHER, Items.CLOCK, ThingsItems.GLEAMING_COMPOUND);
    }

    public static @Nullable Item recallPotionIngredient() {
        if (!CONFIG.enableRecallPotionRecipe()) return null;
        return BuiltInRegistries.ITEM.getOptional(CONFIG.recallPotionIngredient()).orElse(null);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
