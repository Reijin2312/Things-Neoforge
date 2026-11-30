package com.glisco.things.gametest;

import com.glisco.things.Things;
import com.glisco.things.blocks.PlacedItemBlockEntity;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.ContainerKeyItem;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.items.generic.ItemMagnetItem;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.misc.AgglomerateRecipe;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import com.glisco.things.misc.JumpySocksRecipe;
import com.glisco.things.misc.SockUpgradeRecipe;
import com.glisco.things.mixin.access.LockableContainerBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import net.minecraft.world.level.GameType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingBookCategory;

final class GameplayChecks {
    private GameplayChecks() {}

    public static void placedItemRotatesAndReturnsItsStack(GameTestHelper helper) {
        var world = helper.getLevel();
        var support = new BlockPos(0, 0, 0);
        var position = support.above();
        helper.setBlock(support, Blocks.STONE);
        helper.setBlock(position, ThingsBlocks.PLACED_ITEM.defaultBlockState()
                .setValue(BlockStateProperties.FACING, Direction.DOWN));
        var display = (PlacedItemBlockEntity) world.getBlockEntity(helper.absolutePos(position));
        display.setItem(new ItemStack(Items.DIAMOND));
        display.setRotation(7);
        var player = survivalPlayer(helper);
        helper.useBlock(position, player);
        helper.assertTrue(display.getRotation() == 0, "Right-click must wrap rotation from 7 to 0");
        var absolute = helper.absolutePos(position);
        world.getBlockState(absolute).attack(world, absolute, player);
        helper.assertTrue(world.isEmptyBlock(absolute) && player.getInventory().contains(new ItemStack(Items.DIAMOND)),
                "Left-click must remove the display and return its item");
    }

    public static void fixturesHoldWaterAndNeedSupport(GameTestHelper helper) {
        var world = helper.getLevel();
        var support = new BlockPos(0, 0, 0);
        var position = support.above();
        var absolute = helper.absolutePos(position);
        for (var fixture : List.of(ThingsBlocks.STONE_GLOWSTONE_FIXTURE, ThingsBlocks.QUARTZ_GLOWSTONE_FIXTURE,
                ThingsBlocks.DEEPSLATE_GLOWSTONE_FIXTURE)) {
            helper.setBlock(support, Blocks.STONE);
            var state = fixture.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN)
                    .setValue(BlockStateProperties.WATERLOGGED, true);
            helper.assertTrue(state.canSurvive(world, absolute), "Fixture must survive on solid support");
            helper.setBlock(position, state);
            helper.assertTrue(world.getFluidState(absolute).is(Fluids.WATER) && state.getLightEmission() == 15,
                    "Placed fixture must keep its water and full light");
            helper.setBlock(support, Blocks.AIR);
            helper.assertTrue(!world.getBlockState(absolute).is(fixture), "Fixture must break when support is removed");
        }
    }

    public static void diamondPlateRespondsOnlyToPlayers(GameTestHelper helper) {
        var world = helper.getLevel();
        var position = new BlockPos(0, 1, 0);
        var absolute = helper.absolutePos(position);
        helper.setBlock(position.below(), Blocks.STONE);
        helper.setBlock(position, ThingsBlocks.DIAMOND_PRESSURE_PLATE);
        var pig = helper.spawn(EntityType.PIG, position);
        world.getBlockState(absolute).entityInside(world, absolute, pig, net.minecraft.world.entity.InsideBlockEffectApplier.NOOP, false);
        helper.assertTrue(!world.getBlockState(absolute).getValue(BlockStateProperties.POWERED),
                "A mob must not power the diamond plate");
        var player = serverPlayer(helper);
        var center = Vec3.atBottomCenterOf(absolute);
        player.setPos(center.x, center.y, center.z);
        world.addNewPlayer(player);
        try {
            world.getBlockState(absolute).entityInside(world, absolute, player, net.minecraft.world.entity.InsideBlockEffectApplier.NOOP, false);
            helper.assertTrue(world.getBlockState(absolute).getValue(BlockStateProperties.POWERED),
                    "A player standing on the plate must power it");
        } finally {
            player.discard();
        }
    }

    public static void gleamingOresDropPowderOrSilkTouchBlocks(GameTestHelper helper) {
        var world = helper.getLevel();
        var normal = new ItemStack(Items.DIAMOND_PICKAXE);
        var silk = normal.copy();
        silk.enchant(world.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        for (var ore : List.of(ThingsBlocks.GLEAMING_ORE, ThingsBlocks.DEEPSLATE_GLEAMING_ORE)) {
            var state = ore.defaultBlockState();
            var plain = Block.getDrops(state, world, helper.absolutePos(BlockPos.ZERO), null, null, normal);
            var enchanted = Block.getDrops(state, world, helper.absolutePos(BlockPos.ZERO), null, null, silk);
            helper.assertTrue(plain.size() == 1 && plain.get(0).is(ThingsItems.GLEAMING_POWDER),
                    "A normal pickaxe must drop gleaming powder");
            helper.assertTrue(enchanted.size() == 1 && enchanted.get(0).is(ore.asItem()),
                    "Silk Touch must drop the ore block");
        }
    }

    public static void keyLocksChestAndRejectsOtherKeys(GameTestHelper helper) {
        var position = new BlockPos(0, 1, 0);
        helper.setBlock(position, Blocks.CHEST);
        var absolute = helper.absolutePos(position);
        var chest = (BaseContainerBlockEntity) helper.getLevel().getBlockEntity(absolute);
        var player = survivalPlayer(helper);
        var key = new ItemStack(ThingsItems.CONTAINER_KEY);
        var other = new ItemStack(ThingsItems.CONTAINER_KEY);
        key.set(ContainerKeyItem.LOCK, 42);
        other.set(ContainerKeyItem.LOCK, 43);
        player.setShiftKeyDown(true);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
        player.setItemInHand(InteractionHand.MAIN_HAND, key);
        key.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        var lock = ((LockableContainerBlockEntityAccessor) chest).things$getLock();
        helper.assertTrue(lock.unlocksWith(key) && !lock.unlocksWith(other) && !lock.unlocksWith(ItemStack.EMPTY),
                "The lock must recognize only its own key");
        player.setItemInHand(InteractionHand.MAIN_HAND, other);
        other.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(!((LockableContainerBlockEntityAccessor) chest).things$getLock().unlocksWith(other),
                "A wrong key must not clear the lock");
        player.setItemInHand(InteractionHand.MAIN_HAND, key);
        key.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(((LockableContainerBlockEntityAccessor) chest).things$getLock().unlocksWith(ItemStack.EMPTY),
                "The original key must clear the lock on the second use");
    }

    public static void magnetPullsItemAndRecharges(GameTestHelper helper) {
        var world = helper.getLevel();
        var player = survivalPlayer(helper);
        var start = Vec3.atBottomCenterOf(helper.absolutePos(BlockPos.ZERO));
        player.setPos(start.x, start.y, start.z);
        player.setYRot(0);
        player.setXRot(0);
        player.setOldPosAndRot();
        var item = new ItemEntity(world, start.x, start.y + 1.5, start.z + 1.75, new ItemStack(Items.IRON_INGOT));
        world.addFreshEntity(item);
        for (int z = 0; z < 3; z++) helper.setBlock(0, 1, z, Blocks.AIR);
        var magnet = new ItemStack(ThingsItems.ITEM_MAGNET);
        player.setItemInHand(InteractionHand.MAIN_HAND, magnet);
        magnet.use(world, player, InteractionHand.MAIN_HAND);
        helper.assertTrue(item.position().distanceToSqr(start) < 0.01 && magnet.get(ItemMagnetItem.CHARGE) == 150,
                "A use must pull the item in front of the player and consume 50 charge");
        magnet.getItem().inventoryTick(magnet, world, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        helper.assertTrue(magnet.get(ItemMagnetItem.CHARGE) == 152 && magnet.isBarVisible(),
                "The inventory tick must recharge the magnet");
    }

    public static void scepterConsumesAmmoAndSpawnsProjectile(GameTestHelper helper) {
        var world = helper.getLevel();
        var player = survivalPlayer(helper);
        var position = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 1, 0)));
        player.setPos(position.x, position.y, position.z);
        player.setXRot(0);
        player.setYRot(0);
        var scepter = new ItemStack(ThingsItems.INFERNAL_SCEPTER);
        var ammunition = new ItemStack(Items.FIRE_CHARGE, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, scepter);
        player.getInventory().setItem(1, ammunition);
        scepter.use(world, player, InteractionHand.MAIN_HAND);
        scepter.getItem().releaseUsing(scepter, world, player, 71990);
        helper.assertTrue(ammunition.getCount() == 2 && scepter.getDamageValue() == 0,
                "Releasing early must preserve ammo and durability");
        scepter.getItem().releaseUsing(scepter, world, player, 71970);
        helper.assertTrue(ammunition.getCount() == 1 && scepter.getDamageValue() == 1,
                "A charged shot must consume one fire charge and one durability");
        helper.assertTrue(!world.getEntitiesOfClass(net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball.class,
                new AABB(position, position).inflate(4)).isEmpty(), "A charged shot must spawn a fireball");
    }

    public static void sockRecipesPreserveUpgradesAndCapSpeed(GameTestHelper helper) {
        var world = helper.getLevel();
        var jumpRecipe = new JumpySocksRecipe(CraftingBookCategory.MISC);
        var speedRecipe = new SockUpgradeRecipe(CraftingBookCategory.MISC);
        var basic = SocksItem.create(0, false);
        var jumpInput = crafting(helper, basic, new ItemStack(ThingsItems.GLEAMING_COMPOUND),
                new ItemStack(ThingsItems.RABBIT_FOOT_CHARM));
        helper.assertTrue(jumpRecipe.matches(jumpInput, world), "Jumpy recipe must recognize the three ingredients");
        var jumpy = jumpRecipe.assemble(jumpInput, world.registryAccess());
        helper.assertTrue(Boolean.TRUE.equals(jumpy.get(SocksItem.JUMPY_AND_ENABLED)), "Jumpy recipe must enable jump boost");
        helper.assertTrue(!jumpRecipe.matches(crafting(helper, jumpy, new ItemStack(ThingsItems.GLEAMING_COMPOUND),
                new ItemStack(ThingsItems.RABBIT_FOOT_CHARM)), world), "Jumpy recipe must reject already upgraded socks");
        var swiftness = PotionContents.createItemStack(Items.POTION, Potions.STRONG_SWIFTNESS);
        var speedInput = crafting(helper, jumpy, new ItemStack(ThingsItems.GLEAMING_POWDER), swiftness);
        helper.assertTrue(speedRecipe.matches(speedInput, world), "Speed recipe must accept strong swiftness");
        var fast = speedRecipe.assemble(speedInput, world.registryAccess());
        helper.assertTrue(fast.get(SocksItem.SPEED) == 1 && Boolean.TRUE.equals(fast.get(SocksItem.JUMPY_AND_ENABLED)), "Speed upgrade must preserve the jump upgrade");
        var fasterInput = crafting(helper, fast, new ItemStack(ThingsItems.GLEAMING_POWDER), swiftness);
        var fastest = speedRecipe.assemble(fasterInput, world.registryAccess());
        helper.assertTrue(fastest.get(SocksItem.SPEED) == 2 && !speedRecipe.matches(
                crafting(helper, fastest, new ItemStack(ThingsItems.GLEAMING_POWDER), swiftness), world),
                "Speed must stop at level two");
    }

    public static void agglomerationRecipeEnforcesSharedSlots(GameTestHelper helper) {
        var world = helper.getLevel();
        var recipe = new AgglomerateRecipe(CraftingBookCategory.MISC);
        var shell = new ItemStack(ThingsItems.EMPTY_AGGLOMERATION);
        var glove = new ItemStack(ThingsItems.MINING_GLOVES);
        var gauntlet = new ItemStack(ThingsItems.RIOT_GAUNTLET);
        var valid = crafting(helper, shell, glove, gauntlet);
        helper.assertTrue(recipe.matches(valid, world), "Distinct accessories that share a slot must combine");
        var result = recipe.assemble(valid, world.registryAccess());
        var contents = AgglomerationItem.contents(result);
        helper.assertTrue(result.is(ThingsItems.AGGLOMERATION) && contents.size() == 2
                && contents.get(0).is(ThingsItems.MINING_GLOVES) && contents.get(1).is(ThingsItems.RIOT_GAUNTLET),
                "Crafting must retain both ingredient accessories");
        helper.assertTrue(!recipe.matches(crafting(helper, shell, glove, glove.copy()), world)
                && !recipe.matches(crafting(helper, shell, glove, new ItemStack(Items.DIAMOND)), world),
                "Duplicates and ordinary items must be rejected");
    }

    public static void pistonCrushesIngredientsIntoBrokenWatch(GameTestHelper helper) {
        var world = helper.getLevel();
        var position = new BlockPos(0, 1, 0);
        var absolute = helper.absolutePos(position);
        helper.setBlock(position.relative(Direction.SOUTH), Blocks.STONE);
        var leather = helper.spawnItem(Items.LEATHER, position);
        helper.spawnItem(Items.CLOCK, position);
        helper.spawnItem(ThingsItems.GLEAMING_COMPOUND, position);
        // Place the leading edge against the block before simulating a piston step.
        leather.setPos(absolute.getX() + .5, absolute.getY() + .25, absolute.getZ() + .875);
        leather.move(MoverType.PISTON, new Vec3(0, 0, .5));
        helper.assertTrue(!world.getEntitiesOfClass(ItemEntity.class, new AABB(absolute).inflate(1),
                        drop -> drop.getItem().is(ThingsItems.BROKEN_WATCH)).isEmpty(),
                "A piston crushing all three items against a solid block must craft a watch");
    }

    public static void displacementTomeConsumesFuelOnlyWhenTeleporting(GameTestHelper helper) {
        var player = serverPlayer(helper);
        try {
            var start = Vec3.atCenterOf(helper.absolutePos(new BlockPos(0, 1, 0)));
            player.setPos(start.x, start.y, start.z);
            var tome = new ItemStack(ThingsItems.DISPLACEMENT_TOME);
            player.setItemInHand(InteractionHand.MAIN_HAND, tome);
            var menu = new DisplacementTomeScreenHandler(1, player.getInventory(), tome);
            var destination = helper.absolutePos(new BlockPos(1, 1, 0));
            var target = new DisplacementTomeItem.Target(destination, helper.getLevel().dimension(), 0, 0);
            DisplacementTomeItem.storeTeleportTargetInBook(tome, target, "Base", false);
            helper.assertTrue(menu.stillValid(player), "The menu must accept the book still held in hand");
            menu.requestTeleport("Base");
            helper.assertTrue(player.position().distanceToSqr(start) < .01, "Uncharged tome must not teleport");
            int cost = Things.CONFIG.displacementTomeFuelConsumption();
            DisplacementTomeItem.addFuel(tome, cost * 2);
            menu.requestTeleport("Missing");
            helper.assertTrue(tome.get(DisplacementTomeItem.FUEL) == cost * 2, "A missing destination must not consume fuel");
            menu.requestTeleport("Base");
            helper.assertTrue(player.blockPosition().equals(destination) && tome.get(DisplacementTomeItem.FUEL) == cost,
                    "Successful teleport must place the player at the destination and spend one use");
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            helper.assertTrue(!menu.stillValid(player), "Discarding the book must invalidate its menu");
        } finally {
            player.discard();
        }
    }

    public static void cauldronBucketsKeepTheirStack(GameTestHelper helper) {
        var position = new BlockPos(0, 1, 0);
        var absolute = helper.absolutePos(position);
        var world = helper.getLevel();
        var player = survivalPlayer(helper);
        helper.setBlock(position, Blocks.CAULDRON);
        var filled = new ItemStack(ThingsItems.BATER_WUCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, filled);
        helper.useBlock(position, player);
        helper.assertTrue(world.getBlockState(absolute).is(Blocks.WATER_CAULDRON)
                && world.getBlockState(absolute).getValue(LayeredCauldronBlock.LEVEL) == 3
                && player.getMainHandItem().is(ThingsItems.BATER_WUCKET),
                "Bater Wucket must fill a cauldron without being consumed");
        var empty = new ItemStack(ThingsItems.BEMPTY_UCKET);
        player.setItemInHand(InteractionHand.MAIN_HAND, empty);
        helper.useBlock(position, player);
        helper.assertTrue(world.getBlockState(absolute).is(Blocks.CAULDRON)
                && player.getMainHandItem().is(ThingsItems.BEMPTY_UCKET),
                "Bempty Ucket must void the cauldron contents without being consumed");
    }

    private static TestPlayer serverPlayer(GameTestHelper helper) {
        var world = helper.getLevel();
        var profile = new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "things-test");
        var server = world.getServer();
        var player = new TestPlayer(server, world, profile);
        var connection = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND);
        player.connection = new net.minecraft.server.network.ServerGamePacketListenerImpl(server, connection, player, net.minecraft.server.network.CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public boolean hasClientLoaded() {
                return true;
            }

            @Override
            public void send(net.minecraft.network.protocol.Packet<?> packet) {
                // Client packets are outside these server-side scenarios.
            }
        };
        player.setGameMode(GameType.SURVIVAL);
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player)
                .orElseThrow(IllegalStateException::new).reset();
        return player;
    }

    private static final class TestPlayer extends net.minecraft.server.level.ServerPlayer {
        private TestPlayer(net.minecraft.server.MinecraftServer server, net.minecraft.server.level.ServerLevel world,
                           com.mojang.authlib.GameProfile profile) {
            super(server, world, profile, net.minecraft.server.level.ClientInformation.createDefault());
        }

        private void raiseShield() {
            var shield = getMainHandItem();
            startUsingItem(InteractionHand.MAIN_HAND);
            for (int tick = 0; tick < 10; tick++) {
                updateUsingItem(shield);
            }
        }

        private void finishHeldItem() {
            completeUsingItem();
        }
    }

    private static Player survivalPlayer(GameTestHelper helper) {
        return helper.makeMockPlayer(GameType.SURVIVAL);
    }

    private static CraftingInput crafting(GameTestHelper helper, ItemStack first, ItemStack second, ItemStack third) {
        return CraftingInput.of(2, 2, List.of(first, second, third, ItemStack.EMPTY));
    }

    public static void accessoriesApplyAndRemoveStatusEffects(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var monocle = new ItemStack(ThingsItems.MONOCLE);
        var crystal = new ItemStack(ThingsItems.HADES_CRYSTAL);
        var gloves = new ItemStack(ThingsItems.MINING_GLOVES);
        var gauntlet = new ItemStack(ThingsItems.RIOT_GAUNTLET);
        var charm = new ItemStack(ThingsItems.RABBIT_FOOT_CHARM);
        tickAccessory(player, "face", monocle);
        helper.assertTrue(player.hasEffect(MobEffects.NIGHT_VISION), "Monocle must grant night vision");
        unequipAccessory(player, "face", monocle);
        helper.assertTrue(!player.hasEffect(MobEffects.NIGHT_VISION), "Unequipping monocle must remove night vision");
        tickAccessory(player, "necklace", crystal);
        helper.assertTrue(player.hasEffect(MobEffects.FIRE_RESISTANCE), "Hades Crystal must grant fire resistance");
        tickAccessory(player, "hands", gloves);
        helper.assertTrue(player.hasEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Things.MOMENTUM)) && MobEffectUtil.hasDigSpeed(player),
                "Mining Gloves must apply Momentum and make vanilla mining recognize it");
        tickAccessory(player, "hands", gauntlet);
        helper.assertTrue(player.getEffect(MobEffects.STRENGTH) != null
                && player.getEffect(MobEffects.STRENGTH).getAmplifier() == Things.CONFIG.effectLevels.riotGauntletStrength() - 1,
                "Riot Gauntlet must grant the configured Strength level");
        tickAccessory(player, "feet", charm);
        helper.assertTrue(player.hasEffect(MobEffects.JUMP_BOOST), "Rabbit Foot Charm must grant jump boost");
    }

    public static void socksChangeWalkingSpeedAndRespectJumpToggle(GameTestHelper helper) {
        var player = serverPlayer(helper);
        float base = player.getAbilities().getWalkingSpeed();
        var socks = SocksItem.create(2, true);
        tickAccessory(player, "feet", socks);
        helper.assertTrue(Math.abs(player.getAbilities().getWalkingSpeed()
                - (base + 3 * Things.CONFIG.sockPerLevelSpeedAmplifier())) < .001,
                "Third speed tier must add three increments");
        helper.assertTrue(player.hasEffect(MobEffects.JUMP_BOOST), "Enabled jumpy socks must apply jump boost");
        player.removeEffect(MobEffects.JUMP_BOOST);
        socks.set(SocksItem.JUMPY_AND_ENABLED, false);
        tickAccessory(player, "feet", socks);
        helper.assertTrue(!player.hasEffect(MobEffects.JUMP_BOOST), "Disabled jump boost must not be reapplied");
        unequipAccessory(player, "feet", socks);
        helper.assertTrue(Math.abs(player.getAbilities().getWalkingSpeed() - base) < .001,
                "Unequipping socks must restore the original speed");
    }

    public static void equippedAppleFeedsOnlyWhenHungry(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var apple = new ItemStack(Items.APPLE, 3);
        equipAccessory(player, "face", apple);
        player.getFoodData().setFoodLevel(17);
        tickAccessory(player, "face", apple);
        helper.assertTrue(apple.getCount() == 3 && player.getFoodData().getFoodLevel() == 17,
                "Apple must stay equipped above the hunger threshold");
        player.getFoodData().setFoodLevel(12);
        tickAccessory(player, "face", apple);
        helper.assertTrue(apple.getCount() == 2 && player.getFoodData().getFoodLevel() == 16,
                "An equipped apple must consume one item and add four food points");
    }

    public static void watchExtendsEffectsAndAbsorberReducesImpactDamage(GameTestHelper helper) {
        var world = helper.getLevel();
        var normal = serverPlayer(helper);
        var protectedPlayer = serverPlayer(helper);
        equipAccessory(protectedPlayer, "feet", new ItemStack(ThingsItems.SHOCK_ABSORBER));
        normal.causeFallDamage(13, 1, world.damageSources().fall());
        protectedPlayer.causeFallDamage(13, 1, world.damageSources().fall());
        helper.assertTrue(normal.getHealth() < 20 && protectedPlayer.getHealth() > normal.getHealth(),
                "Expected reduced fall damage, health was " + normal.getHealth() + " vs " + protectedPlayer.getHealth());
        equipAccessory(protectedPlayer, "watch", new ItemStack(ThingsItems.BROKEN_WATCH));
        normal.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100, 0));
        protectedPlayer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 100, 0));
        for (int tick = 0; tick < 6; tick++) {
            normal.getEffect(MobEffects.NIGHT_VISION).tickServer(world, normal, () -> {});
            protectedPlayer.getEffect(MobEffects.NIGHT_VISION).tickServer(world, protectedPlayer, () -> {});
        }
        helper.assertTrue(normal.getEffect(MobEffects.NIGHT_VISION).getDuration() == 94
                && protectedPlayer.getEffect(MobEffects.NIGHT_VISION).getDuration() == 96,
                "Broken Watch must skip one countdown tick in every three");

        var exposedFlyer = serverPlayer(helper);
        var protectedFlyer = serverPlayer(helper);
        equipAccessory(protectedFlyer, "feet", new ItemStack(ThingsItems.SHOCK_ABSORBER));
        exposedFlyer.hurtServer(world, world.damageSources().flyIntoWall(), 12);
        protectedFlyer.hurtServer(world, world.damageSources().flyIntoWall(), 12);
        helper.assertTrue(exposedFlyer.getHealth() == 8 && protectedFlyer.getHealth() == 17,
                "Shock Absorber must reduce Elytra collision damage to one quarter");
    }

    public static void armExtenderAddsBothReachAttributes(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var extender = new ItemStack(ThingsItems.ARM_EXTENDER);
        var context = slot(player, "hands");
        var modifiers = ((com.glisco.things.compat.curios.ThingsCurio) extender.getItem())
                .getModifiers(extender, context, player, Things.id("reach_test"));
        helper.assertTrue(modifiers.get(Attributes.BLOCK_INTERACTION_RANGE).stream().anyMatch(modifier -> modifier.amount() == 2)
                && modifiers.get(Attributes.ENTITY_INTERACTION_RANGE).stream().anyMatch(modifier -> modifier.amount() == 2),
                "Arm Extender must add two blocks of block and entity reach");
    }

    public static void almanacAndRecallPotionKeepTheirUseContract(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var potion = new ItemStack(ThingsItems.RECALL_POTION, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, potion);
        potion.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem() && player.getUseItem() == potion
                && potion.getItem().getUseDuration(potion, player) == 15,
                "Recall Potion must start a fifteen-tick drink");
        player.finishHeldItem();
        helper.assertTrue(player.getMainHandItem().is(ThingsItems.RECALL_POTION) && player.getMainHandItem().getCount() == 2,
                "A player without a respawn point must keep the potion");

        var destination = helper.absolutePos(new BlockPos(1, 1, 1));
        helper.setBlock(new BlockPos(1, 0, 1), Blocks.STONE);
        helper.setBlock(new BlockPos(1, 1, 1), Blocks.AIR);
        helper.setBlock(new BlockPos(1, 2, 1), Blocks.AIR);
        var origin = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(0, 0, 0)));
        player.setPos(origin.x, origin.y, origin.z);
        var spawn = net.minecraft.world.level.storage.LevelData.RespawnData.of(
                helper.getLevel().dimension(), destination, 0, 0);
        player.setRespawnPosition(new net.minecraft.server.level.ServerPlayer.RespawnConfig(spawn, true), false);

        player.getMainHandItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "Recall potion must start drinking with a spawn point");
        player.finishHeldItem();
        helper.assertTrue(player.position().distanceToSqr(Vec3.atCenterOf(destination)) < 1
                        && player.getMainHandItem().is(ThingsItems.RECALL_POTION)
                        && player.getMainHandItem().getCount() == 1
                        && player.getInventory().countItem(Items.GLASS_BOTTLE) == 1,
                "Recall potion must teleport to the respawn point, use one dose and return a glass bottle");
        helper.assertTrue(ThingsItems.THINGS_ALMANAC.getDefaultInstance().getMaxStackSize() == 1,
                "Almanac must remain a unique held book");
    }

    private static top.theillusivec4.curios.api.SlotContext slot(Player player, String id) {
        return new top.theillusivec4.curios.api.SlotContext(id.equals("watch") ? "hands" : id, player, 0, false, true);
    }

    private static void equipAccessory(Player player, String name, ItemStack stack) {
        var inventory = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).orElseThrow(IllegalStateException::new);
        inventory.setEquippedCurio(slot(player, name).identifier(), 0, stack);
    }

    private static void tickAccessory(Player player, String name, ItemStack stack) {
        top.theillusivec4.curios.api.CuriosApi.getCurio(stack).orElseThrow(IllegalStateException::new)
                .curioTick(slot(player, name));
    }

    private static void unequipAccessory(Player player, String name, ItemStack stack) {
        top.theillusivec4.curios.api.CuriosApi.getCurio(stack).orElseThrow(IllegalStateException::new)
                .onUnequip(slot(player, name), ItemStack.EMPTY);
    }

    public static void hardeningCatalystWorksInAnvil(GameTestHelper helper) {
        var player = survivalPlayer(helper);
        var menu = new net.minecraft.world.inventory.AnvilMenu(1, player.getInventory());
        var pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.setDamageValue(16);
        menu.getSlot(0).set(pickaxe);
        menu.getSlot(1).set(new ItemStack(ThingsItems.HARDENING_CATALYST));
        var result = menu.getSlot(2).getItem();
        helper.assertTrue(result.is(Items.DIAMOND_PICKAXE) && result.has(net.minecraft.core.component.DataComponents.UNBREAKABLE) && result.getDamageValue() == 16,
                "The anvil must harden a copy of the tool and preserve its damage");
        helper.assertTrue(menu.getCost() == 30, "Hardening must cost thirty experience levels");
        player.experienceLevel = 29;
        helper.assertTrue(!menu.getSlot(2).mayPickup(player), "Level 29 must not be enough");
        player.experienceLevel = 30;
        helper.assertTrue(menu.getSlot(2).mayPickup(player), "A player with level 30 must be able to take the result");
        menu.getSlot(0).set(new ItemStack(Items.DIAMOND));
        helper.assertTrue(menu.getSlot(2).getItem().isEmpty(), "A catalyst must not harden non-damageable items");
    }

    public static void luckyAccessoryChangesPoisonousPotatoConsumption(GameTestHelper helper) {
        var player = serverPlayer(helper);
        equipAccessory(player, "necklace", new ItemStack(ThingsItems.LUCK_OF_THE_IRISH));
        player.getFoodData().setFoodLevel(10);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
        var potato = new ItemStack(Items.POISONOUS_POTATO);
        player.setItemInHand(InteractionHand.MAIN_HAND, potato);
        potato.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "The player must start eating the potato");
        player.finishHeldItem();
        helper.assertTrue(!player.hasEffect(MobEffects.POISON) && player.hasEffect(MobEffects.LUCK)
                && player.hasEffect(MobEffects.REGENERATION), "Equipped charm must replace poisoning with beneficial effects");
    }

    public static void placeboCanPreservePotionAfterDrinking(GameTestHelper helper) {
        var unequipped = serverPlayer(helper);
        drinkSwiftness(helper, unequipped);
        helper.assertTrue(unequipped.getMainHandItem().is(Items.GLASS_BOTTLE),
                "A regular potion must leave a glass bottle without Placebo, held " + unequipped.getMainHandItem());
        var player = serverPlayer(helper);
        equipAccessory(player, "necklace", new ItemStack(ThingsItems.PLACEBO));
        player.getRandom().setSeed(74);
        boolean saved = false;
        for (int attempt = 0; attempt < 16 && !saved; attempt++) {
            drinkSwiftness(helper, player);
            saved = player.getMainHandItem().is(Items.POTION);
        }
        helper.assertTrue(saved && player.hasEffect(MobEffects.SPEED),
                "Placebo must preserve the potion and apply its effect, saved=" + saved + ", effects=" + player.getActiveEffects());
    }

    private static void drinkSwiftness(GameTestHelper helper, TestPlayer player) {
        var potion = PotionContents.createItemStack(Items.POTION, Potions.STRONG_SWIFTNESS);
        player.setItemInHand(InteractionHand.MAIN_HAND, potion);
        potion.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "The player must start drinking the potion");
        player.finishHeldItem();
    }

    public static void waxGlandAddsBuoyancyInFluids(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var water = new BlockPos(0, 1, 0);
        helper.setBlock(water, Blocks.WATER);
        helper.setBlock(water.above(), Blocks.WATER);
        var pos = Vec3.atBottomCenterOf(helper.absolutePos(water));
        player.setPos(pos.x, pos.y, pos.z);
        player.baseTick();
        helper.assertTrue(player.isInWater(), "The wearer must actually be immersed in water");
        var gland = new ItemStack(ThingsItems.ENCHANTED_WAX_GLAND);
        player.setDeltaMovement(Vec3.ZERO);
        tickAccessory(player, "feet", gland);
        helper.assertTrue(player.getDeltaMovement().y > 0, "Wax Gland must add upward movement in water");

        var lava = new BlockPos(2, 1, 0);
        helper.setBlock(lava, Blocks.LAVA);
        helper.setBlock(lava.above(), Blocks.LAVA);
        var lavaPosition = Vec3.atBottomCenterOf(helper.absolutePos(lava));
        var swimmerWithCrystal = serverPlayer(helper);
        equipAccessory(swimmerWithCrystal, "necklace", new ItemStack(ThingsItems.HADES_CRYSTAL));
        for (var swimmer : List.of(serverPlayer(helper), swimmerWithCrystal)) {
            swimmer.setPos(lavaPosition.x, lavaPosition.y, lavaPosition.z);
            swimmer.baseTick();
            helper.assertTrue(swimmer.isInLava(), "The wearer must actually be immersed in lava");
            swimmer.setDeltaMovement(Vec3.ZERO);
            tickAccessory(swimmer, "feet", gland);
            double expected = swimmer == swimmerWithCrystal ? 0.02 : 0;
            helper.assertTrue(Math.abs(swimmer.getDeltaMovement().y - expected) < 0.0001,
                    "Wax Gland must add lava buoyancy only with Hades Crystal");
        }
    }

    public static void enderPouchOpensOnlyWhileEquipped(GameTestHelper helper) {
        var unequipped = serverPlayer(helper);
        com.glisco.things.ThingsNetwork.openEnderPouch(unequipped);
        helper.assertTrue(unequipped.containerMenu == unequipped.inventoryMenu, "A player without the pouch must not open the menu");
        var player = serverPlayer(helper);
        var pouch = new ItemStack(ThingsItems.ENDER_POUCH);
        equipAccessory(player, "belt", pouch);
        helper.assertTrue(com.glisco.things.compat.curios.ThingsEquipment.equipped(player, ThingsItems.ENDER_POUCH),
                "Curios must recognize the equipped pouch");
        player.getEnderChestInventory().setItem(0, new ItemStack(Items.DIAMOND));
        com.glisco.things.ThingsNetwork.openEnderPouch(player);
        helper.assertTrue(player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu
                && menu.getContainer() == player.getEnderChestInventory()
                && menu.getSlot(0).getItem().is(Items.DIAMOND),
                "The pouch must open the player's existing ender chest inventory, menu was " + player.containerMenu.getClass().getSimpleName());
        player.closeContainer();
    }

    public static void mossNecklaceRegeneratesInBrightLight(GameTestHelper helper) {
        var player = serverPlayer(helper);
        var standing = new BlockPos(1, 0, 1);
        helper.setBlock(standing.east(), Blocks.GLOWSTONE);
        var position = Vec3.atBottomCenterOf(helper.absolutePos(standing));
        player.setPos(position.x, position.y, position.z);
        var necklace = new ItemStack(ThingsItems.MOSS_NECKLACE);
        equipAccessory(player, "necklace", necklace);
        helper.succeedWhen(() -> {
            helper.assertTrue(helper.getLevel().getBrightness(net.minecraft.world.level.LightLayer.BLOCK,
                    player.blockPosition()) > 7, "Glowstone must light the wearer's position");
            tickAccessory(player, "necklace", necklace);
            helper.assertTrue(player.hasEffect(MobEffects.REGENERATION), "Moss Necklace must grant Regeneration in bright light");
            unequipAccessory(player, "necklace", necklace);
            helper.assertTrue(!player.hasEffect(MobEffects.REGENERATION), "Removing Moss Necklace must remove Regeneration");
        });
    }

    public static void retributionGrantsStrengthAfterBlocking(GameTestHelper helper) {
        var world = helper.getLevel();
        var player = serverPlayer(helper);
        var position = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 0, 0)));
        player.setPos(position.x, position.y, position.z);
        player.setYRot(0);
        player.setXRot(0);
        var attacker = helper.spawn(EntityType.PIG, new BlockPos(1, 0, 1));
        var shield = new ItemStack(Items.SHIELD);
        player.setItemInHand(InteractionHand.MAIN_HAND, shield);
        player.raiseShield();
        player.hurtServer(world, world.damageSources().mobAttack(attacker), 3);
        helper.assertTrue(player.getHealth() == 20 && !player.hasEffect(MobEffects.STRENGTH),
                "An ordinary shield must block damage without granting Strength");
        player.stopUsingItem();
        shield.enchant(world.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                        .getOrThrow(com.glisco.things.Things.RETRIBUTION), 1);
        player.raiseShield();
        player.hurtServer(world, world.damageSources().mobAttack(attacker), 3);
        helper.assertTrue(player.getHealth() == 20 && player.hasEffect(MobEffects.STRENGTH),
                "Blocking an attack with Retribution must grant Strength");
    }

    public static void brewingStandMakesRecallPotions(GameTestHelper helper) {
        var world = helper.getLevel();
        var relative = new BlockPos(1, 0, 1);
        helper.setBlock(relative, Blocks.BREWING_STAND);
        var position = helper.absolutePos(relative);
        var stand = (net.minecraft.world.level.block.entity.BrewingStandBlockEntity) world.getBlockEntity(position);
        stand.setItem(0, PotionContents.createItemStack(Items.POTION, Potions.AWKWARD));
        stand.setItem(1, new ItemStack(Items.GLASS_BOTTLE));
        stand.setItem(3, new ItemStack(com.glisco.things.Things.recallPotionIngredient()));
        stand.setItem(4, new ItemStack(Items.BLAZE_POWDER));
        for (int tick = 0; tick <= 400; tick++) {
            net.minecraft.world.level.block.entity.BrewingStandBlockEntity.serverTick(world, position,
                    world.getBlockState(position), stand);
        }
        helper.assertTrue(stand.getItem(0).is(ThingsItems.RECALL_POTION) && stand.getItem(1).is(Items.GLASS_BOTTLE)
                        && stand.getItem(3).isEmpty(),
                "The stand must brew only the awkward potion and consume the Recall reagent");
    }
}
