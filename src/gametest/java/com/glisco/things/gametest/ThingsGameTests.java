package com.glisco.things.gametest;

import com.glisco.things.Things;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.misc.LegacyItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vazkii.patchouli.common.book.BookRegistry;

@GameTestHolder(Things.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ThingsGameTests {
    private ThingsGameTests() {}

    @GameTest(template = "empty")
    public static void itemsBlocksRecipesAndBookLoad(GameTestHelper helper) {
        ThingsItems.ITEMS.forEach((name, item) ->
                helper.assertTrue(BuiltInRegistries.ITEM.get(Things.id(name)) == item, "Missing item " + name));
        ThingsBlocks.BLOCKS.forEach((name, block) ->
                helper.assertTrue(BuiltInRegistries.BLOCK.get(Things.id(name)) == block, "Missing block " + name));

        var recipes = helper.getLevel().getRecipeManager();
        for (String recipe : java.util.List.of(
                "agglomerate", "arm_extender", "bater_wucket", "container_key", "deepslate_glowstone_fixture",
                "diamond_pressure_plate", "displacement_page", "displacement_tome", "empty_agglomeration", "enchanted_wax_gland",
                "ender_pouch", "gleaming_compound", "hades_crystal", "hardening_catalyst", "infernal_scepter",
                "item_magnet", "jumpy_sock_crafting", "luck_of_the_irish", "mining_gloves", "monocle",
                "moss_necklace", "placebo", "quartz_glowstone_fixture", "rabbit_foot_charm", "riot_gauntlet",
                "shock_absorber", "sock_upgrade_crafting", "socks", "stone_glowstone_fixture", "things_almanac")) {
            helper.assertTrue(recipes.byKey(Things.id(recipe)).isPresent(), "Missing recipe " + recipe);
        }
        helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.PLACED_FEATURE)
                .containsKey(Things.id("ore_gleaming")), "Missing gleaming ore placement");
        var almanac = BookRegistry.INSTANCE.books.get(Things.id("almanac"));
        helper.assertTrue(almanac != null && almanac.getBookItem().is(ThingsItems.THINGS_ALMANAC),
                "Almanac must use its original item");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void tomeAndAgglomerationSurviveItemSerialization(GameTestHelper helper) {
        var tome = new ItemStack(ThingsItems.DISPLACEMENT_TOME);
        var target = new DisplacementTomeItem.Target(new BlockPos(12, 64, -35), helper.getLevel().dimension(), 10, 15);
        DisplacementTomeItem.storeTeleportTargetInBook(tome, target, "Home", false);
        DisplacementTomeItem.addFuel(tome, 12);
        helper.assertTrue(!DisplacementTomeItem.rename(tome, "Home"), "Incomplete rename should be rejected");
        helper.assertTrue(DisplacementTomeItem.rename(tome, "Home:Base"), "Valid rename should work");
        var restored = ItemStack.of(tome.save(new CompoundTag()));
        var targets = LegacyItemData.getCompound(restored, DisplacementTomeItem.TARGETS);
        helper.assertTrue(restored.is(ThingsItems.DISPLACEMENT_TOME)
                && LegacyItemData.getInt(restored, DisplacementTomeItem.FUEL) == 12
                && target.equals(DisplacementTomeItem.Target.get(targets, "Base")),
                "The tome lost fuel or its saved destination");

        var nested = AgglomerationItem.createStack(new ItemStack(ThingsItems.MONOCLE), new ItemStack(ThingsItems.ENDER_POUCH));
        AgglomerationItem.scrollSelectedStack(nested);
        var restoredNest = ItemStack.of(nested.save(new CompoundTag()));
        var contents = AgglomerationItem.contents(restoredNest);
        helper.assertTrue(contents.size() == 2 && contents.get(0).is(ThingsItems.MONOCLE)
                && contents.get(1).is(ThingsItems.ENDER_POUCH)
                && LegacyItemData.getByte(restoredNest, AgglomerationItem.SELECTED_TRINKET_KEY) == 1,
                "Agglomeration lost an accessory or its selected index");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bucketExposesItsNativeFluidCapability(GameTestHelper helper) {
        var bucket = new ItemStack(ThingsItems.BATER_WUCKET);
        var water = bucket.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElseThrow(IllegalStateException::new);
        helper.assertTrue(water.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE).getFluid() == Fluids.WATER,
                "Bater Wucket did not provide water");
        helper.assertTrue(water.drain(FluidType.BUCKET_VOLUME, FluidAction.EXECUTE).getAmount() == FluidType.BUCKET_VOLUME,
                "Bater Wucket ran out of water");
        helper.assertTrue(water.getContainer() == bucket, "Automation must preserve the Things bucket item");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void placedItemRotatesAndReturnsItsStack(GameTestHelper helper) {
        GameplayChecks.placedItemRotatesAndReturnsItsStack(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void fixturesHoldWaterAndNeedSupport(GameTestHelper helper) {
        GameplayChecks.fixturesHoldWaterAndNeedSupport(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void diamondPlateRespondsOnlyToPlayers(GameTestHelper helper) {
        GameplayChecks.diamondPlateRespondsOnlyToPlayers(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void gleamingOresDropPowderOrSilkTouchBlocks(GameTestHelper helper) {
        GameplayChecks.gleamingOresDropPowderOrSilkTouchBlocks(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void keyLocksChestAndRejectsOtherKeys(GameTestHelper helper) {
        GameplayChecks.keyLocksChestAndRejectsOtherKeys(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void magnetPullsItemAndRecharges(GameTestHelper helper) {
        GameplayChecks.magnetPullsItemAndRecharges(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void scepterConsumesAmmoAndSpawnsProjectile(GameTestHelper helper) {
        GameplayChecks.scepterConsumesAmmoAndSpawnsProjectile(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sockRecipesPreserveUpgradesAndCapSpeed(GameTestHelper helper) {
        GameplayChecks.sockRecipesPreserveUpgradesAndCapSpeed(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void agglomerationRecipeEnforcesSharedSlots(GameTestHelper helper) {
        GameplayChecks.agglomerationRecipeEnforcesSharedSlots(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void pistonCrushesIngredientsIntoBrokenWatch(GameTestHelper helper) {
        GameplayChecks.pistonCrushesIngredientsIntoBrokenWatch(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void displacementTomeConsumesFuelOnlyWhenTeleporting(GameTestHelper helper) {
        GameplayChecks.displacementTomeConsumesFuelOnlyWhenTeleporting(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void cauldronBucketsKeepTheirStack(GameTestHelper helper) {
        GameplayChecks.cauldronBucketsKeepTheirStack(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void accessoriesApplyAndRemoveStatusEffects(GameTestHelper helper) {
        GameplayChecks.accessoriesApplyAndRemoveStatusEffects(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void socksChangeWalkingSpeedAndRespectJumpToggle(GameTestHelper helper) {
        GameplayChecks.socksChangeWalkingSpeedAndRespectJumpToggle(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void equippedAppleFeedsOnlyWhenHungry(GameTestHelper helper) {
        GameplayChecks.equippedAppleFeedsOnlyWhenHungry(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void watchExtendsEffectsAndAbsorberReducesImpactDamage(GameTestHelper helper) {
        GameplayChecks.watchExtendsEffectsAndAbsorberReducesImpactDamage(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void armExtenderAddsBothReachAttributes(GameTestHelper helper) {
        GameplayChecks.armExtenderAddsBothReachAttributes(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void almanacAndRecallPotionKeepTheirUseContract(GameTestHelper helper) {
        GameplayChecks.almanacAndRecallPotionKeepTheirUseContract(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hardeningCatalystWorksInAnvil(GameTestHelper helper) {
        GameplayChecks.hardeningCatalystWorksInAnvil(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void luckyAccessoryChangesPoisonousPotatoConsumption(GameTestHelper helper) {
        GameplayChecks.luckyAccessoryChangesPoisonousPotatoConsumption(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void placeboCanPreservePotionAfterDrinking(GameTestHelper helper) {
        GameplayChecks.placeboCanPreservePotionAfterDrinking(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void waxGlandAddsBuoyancyInFluids(GameTestHelper helper) {
        GameplayChecks.waxGlandAddsBuoyancyInFluids(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void enderPouchOpensOnlyWhileEquipped(GameTestHelper helper) {
        GameplayChecks.enderPouchOpensOnlyWhileEquipped(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mossNecklaceRegeneratesInBrightLight(GameTestHelper helper) {
        GameplayChecks.mossNecklaceRegeneratesInBrightLight(helper);
    }

    @GameTest(template = "empty")
    public static void retributionGrantsStrengthAfterBlocking(GameTestHelper helper) {
        GameplayChecks.retributionGrantsStrengthAfterBlocking(helper);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void brewingStandMakesRecallPotions(GameTestHelper helper) {
        GameplayChecks.brewingStandMakesRecallPotions(helper);
        helper.succeed();
    }
}
