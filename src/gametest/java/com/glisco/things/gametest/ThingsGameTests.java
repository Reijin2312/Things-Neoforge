package com.glisco.things.gametest;

import com.glisco.things.Things;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import com.mojang.serialization.MapCodec;

import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidType;

@EventBusSubscriber(modid = Things.MOD_ID)
public final class ThingsGameTests {
    private ThingsGameTests() {}

    @SubscribeEvent
    public static void registerGameTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(Things.id("mechanics"), new TestEnvironmentDefinition.AllOf());
        register(event, environment, "items_blocks_recipes_and_almanac", ThingsGameTests::itemsBlocksRecipesAndBookLoad);
        register(event, environment, "item_data_round_trip", ThingsGameTests::tomeAndAgglomerationSurviveItemSerialization);
        register(event, environment, "wucket_fluid_capabilities", ThingsGameTests::bucketsExposeTheirNativeFluidCapabilities);
    }

    private static void register(RegisterGameTestsEvent event, Holder<TestEnvironmentDefinition<?>> environment,
                                 String name, Consumer<GameTestHelper> test) {
        var data = new TestData<>(environment, Things.id("empty"), 200, 0, true);
        event.registerTest(Things.id(name), new TestInstance(data, test));
    }

    private static final class TestInstance extends GameTestInstance {
        private final Consumer<GameTestHelper> test;

        private TestInstance(TestData<Holder<TestEnvironmentDefinition<?>>> data, Consumer<GameTestHelper> test) {
            super(data);
            this.test = test;
        }

        @Override public void run(GameTestHelper helper) { test.accept(helper); }
        @Override public MapCodec<? extends GameTestInstance> codec() { return FunctionGameTestInstance.CODEC; }
        @Override protected MutableComponent typeDescription() { return Component.literal("Things mechanics"); }
    }

    public static void itemsBlocksRecipesAndBookLoad(GameTestHelper helper) {
        ThingsItems.entries().forEach((name, item) ->
                helper.assertTrue(BuiltInRegistries.ITEM.getValue(Things.id(name)) == item, "Missing item " + name));
        ThingsBlocks.entries().forEach((name, block) ->
                helper.assertTrue(BuiltInRegistries.BLOCK.getValue(Things.id(name)) == block, "Missing block " + name));

        var recipes = helper.getLevel().recipeAccess();
        for (String recipe : new String[] {"displacement_tome", "bater_wucket", "agglomerate", "empty_agglomeration"}) {
            helper.assertTrue(recipes.byKey(ResourceKey.create(Registries.RECIPE, Things.id(recipe))).isPresent(), "Missing recipe " + recipe);
        }
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
                .get(ResourceKey.create(Registries.PLACED_FEATURE, Things.id("ore_gleaming"))).isPresent(), "Missing gleaming ore placement");
        var pickaxe = new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE);
        var silkTouch = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH);
        for (var ore : java.util.List.of(ThingsBlocks.GLEAMING_ORE, ThingsBlocks.DEEPSLATE_GLEAMING_ORE)) {
            var state = ore.defaultBlockState();
            var plainDrops = net.minecraft.world.level.block.Block.getDrops(state, helper.getLevel(),
                    BlockPos.ZERO, null, null, pickaxe);
            helper.assertTrue(plainDrops.size() == 1 && plainDrops.getFirst().is(ThingsItems.GLEAMING_POWDER),
                    "A normal pickaxe should drop gleaming powder");
            var silkPickaxe = pickaxe.copy();
            silkPickaxe.enchant(silkTouch, 1);
            var silkDrops = net.minecraft.world.level.block.Block.getDrops(state, helper.getLevel(),
                    BlockPos.ZERO, null, null, silkPickaxe);
            helper.assertTrue(silkDrops.size() == 1 && silkDrops.getFirst().is(ore.asItem()),
                    "Silk Touch should drop the ore block");
        }
        var brewingKey = ResourceKey.create(
                Registries.RECIPE, Things.id("recall_potion"));
        var brewing = recipes.byKey(brewingKey).orElseThrow().value();
        helper.assertTrue(brewing instanceof net.minecraft.world.item.crafting.BrewingRecipe,
                "Recall Potion must load as a brewing recipe");
        var recipe = (net.minecraft.world.item.crafting.BrewingRecipe) brewing;
        var awkward = net.minecraft.world.item.alchemy.PotionContents.createItemStack(
                net.minecraft.world.item.Items.POTION, net.minecraft.world.item.alchemy.Potions.AWKWARD);
        var ingredient = Things.recallPotionIngredient();
        helper.assertTrue(ingredient != null, "Recall Potion needs a configured ingredient");
        var brewInput = new net.minecraft.world.item.crafting.BrewingInput(awkward, new ItemStack(ingredient));
        helper.assertTrue(recipe.matches(brewInput) && recipe.assemble(brewInput).is(ThingsItems.RECALL_POTION),
                "Recall Potion recipe must brew from an awkward potion");
        helper.assertTrue(ThingsItems.THINGS_ALMANAC instanceof com.glisco.things.items.generic.AlmanacItem,
                "Almanac must use its original item");
        helper.succeed();
    }

    public static void tomeAndAgglomerationSurviveItemSerialization(GameTestHelper helper) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var tome = new ItemStack(ThingsItems.DISPLACEMENT_TOME);
        var target = new DisplacementTomeItem.Target(new BlockPos(12, 64, -35), helper.getLevel().dimension(), 10, 15);
        DisplacementTomeItem.storeTeleportTargetInBook(tome, target, "Home", false);
        DisplacementTomeItem.addFuel(tome, 12);
        helper.assertTrue(!DisplacementTomeItem.rename(tome, "Home"), "Incomplete rename should be rejected");
        helper.assertTrue(DisplacementTomeItem.rename(tome, "Home:Base"), "Valid rename should work");
        var restored = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, tome).getOrThrow()).getOrThrow();
        helper.assertTrue(restored.is(ThingsItems.DISPLACEMENT_TOME)
                && restored.get(DisplacementTomeItem.FUEL) == 12
                && target.equals(restored.get(DisplacementTomeItem.TARGETS).get("Base")),
                "The tome lost fuel or its saved destination");

        var nested = AgglomerationItem.createStack(new ItemStack(ThingsItems.MONOCLE), new ItemStack(ThingsItems.ENDER_POUCH));
        AgglomerationItem.scrollSelectedStack(nested);
        var restoredNest = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, nested).getOrThrow()).getOrThrow();
        var contents = AgglomerationItem.contents(restoredNest);
        helper.assertTrue(contents.size() == 2 && contents.get(0).is(ThingsItems.MONOCLE)
                && contents.get(1).is(ThingsItems.ENDER_POUCH) && AgglomerationItem.getSelectedIndex(restoredNest) == 1,
                "Agglomeration lost a nested accessory or its selected index");
        helper.succeed();
    }

    public static void bucketsExposeTheirNativeFluidCapabilities(GameTestHelper helper) {
        var full = new ItemStack(ThingsItems.BATER_WUCKET);
        var empty = new ItemStack(ThingsItems.BEMPTY_UCKET);
        var water = ItemAccess.forStack(full).getCapability(Capabilities.Fluid.ITEM);
        var emptyTank = ItemAccess.forStack(empty).getCapability(Capabilities.Fluid.ITEM);
        helper.assertTrue(water != null && emptyTank != null, "Both items must expose fluid capabilities");
        var resource = FluidResource.of(Fluids.WATER);
        try (var transaction = Transaction.openRoot()) {
            helper.assertTrue(water.extract(resource, FluidType.BUCKET_VOLUME, transaction) == FluidType.BUCKET_VOLUME,
                    "Bater Wucket did not provide water");
            helper.assertTrue(water.extract(resource, FluidType.BUCKET_VOLUME, transaction) == FluidType.BUCKET_VOLUME,
                    "Bater Wucket ran out of water");
            helper.assertTrue(emptyTank.extract(resource, FluidType.BUCKET_VOLUME, transaction) == 0
                    && emptyTank.insert(resource, FluidType.BUCKET_VOLUME, transaction) == 0,
                    "Bempty Ucket must remain empty when used by automation");
            transaction.commit();
        }
        helper.succeed();
    }
}
