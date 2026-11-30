package com.glisco.things.gametest;

import com.glisco.things.Things;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import io.wispforest.accessories.impl.AccessoryNestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import vazkii.patchouli.common.book.BookRegistry;

@GameTestHolder(Things.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ThingsGameTests {
    private ThingsGameTests() {}

    @GameTest(template = "empty")
    public static void itemsBlocksRecipesAndBookLoad(GameTestHelper helper) {
        ThingsItems.entries().forEach((name, item) ->
                helper.assertTrue(BuiltInRegistries.ITEM.get(Things.id(name)) == item, "Missing item " + name));
        ThingsBlocks.entries().forEach((name, block) ->
                helper.assertTrue(BuiltInRegistries.BLOCK.get(Things.id(name)) == block, "Missing block " + name));

        var recipes = helper.getLevel().getRecipeManager();
        for (String recipe : new String[] {"displacement_tome", "bater_wucket", "agglomerate", "empty_agglomeration"}) {
            helper.assertTrue(recipes.byKey(Things.id(recipe)).isPresent(), "Missing recipe " + recipe);
        }
        helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE)
                .containsKey(Things.id("ore_gleaming")), "Missing gleaming ore placement");
        var almanac = BookRegistry.INSTANCE.books.get(Things.id("almanac"));
        helper.assertTrue(almanac != null && almanac.getBookItem().is(ThingsItems.THINGS_ALMANAC),
                "Almanac is not registered with its original item");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void tomeAndAgglomerationSurviveItemSerialization(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        var tome = new ItemStack(ThingsItems.DISPLACEMENT_TOME);
        var target = new DisplacementTomeItem.Target(new BlockPos(12, 64, -35), helper.getLevel().dimension(), 10, 15);
        DisplacementTomeItem.storeTeleportTargetInBook(tome, target, "Home", false);
        DisplacementTomeItem.addFuel(tome, 12);
        helper.assertTrue(!DisplacementTomeItem.rename(tome, "Home"), "Incomplete rename should be rejected");
        helper.assertTrue(DisplacementTomeItem.rename(tome, "Home:Base"), "Valid rename should work");
        var restored = ItemStack.parse(registries, tome.save(registries)).orElseThrow();
        helper.assertTrue(restored.is(ThingsItems.DISPLACEMENT_TOME)
                && restored.get(DisplacementTomeItem.FUEL) == 12
                && target.equals(restored.get(DisplacementTomeItem.TARGETS).get("Base")),
                "The tome lost fuel or its saved destination");

        var nested = AgglomerationItem.createStack(new ItemStack(ThingsItems.MONOCLE), new ItemStack(ThingsItems.ENDER_POUCH));
        AgglomerationItem.scrollSelectedStack(nested);
        var restoredNest = ItemStack.parse(registries, nested.save(registries)).orElseThrow();
        var contents = AccessoryNestUtils.getData(restoredNest).accessories();
        helper.assertTrue(contents.size() == 2 && contents.get(0).is(ThingsItems.MONOCLE)
                && contents.get(1).is(ThingsItems.ENDER_POUCH) && AgglomerationItem.getSelectedIndex(restoredNest) == 1,
                "Agglomeration lost a nested accessory or its selected index");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bucketsExposeTheirNativeFluidCapabilities(GameTestHelper helper) {
        var full = new ItemStack(ThingsItems.BATER_WUCKET);
        var empty = new ItemStack(ThingsItems.BEMPTY_UCKET);
        var water = Capabilities.FluidHandler.ITEM.getCapability(full, null);
        var voidBucket = Capabilities.FluidHandler.ITEM.getCapability(empty, null);
        helper.assertTrue(water != null && voidBucket != null, "Both Things buckets need a fluid capability");
        helper.assertTrue(water.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE).is(Fluids.WATER),
                "Bater Wucket did not provide water");
        helper.assertTrue(water.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE).getAmount() == FluidType.BUCKET_VOLUME,
                "Bater Wucket ran out of water");
        helper.assertTrue(voidBucket.drain(FluidType.BUCKET_VOLUME, FluidAction.SIMULATE).isEmpty()
                && voidBucket.fill(new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME), FluidAction.EXECUTE) == 0,
                "Bempty Ucket must remain empty when used by automation");
        helper.assertTrue(water.getContainer() == full && voidBucket.getContainer() == empty,
                "Automation must preserve the Things bucket item");
        helper.succeed();
    }
}
