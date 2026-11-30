package com.glisco.things.items.generic;

import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RecallPotionItem extends Item {

    public RecallPotionItem() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 15;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        return ItemUtils.startUsingInstantly(world, user, hand);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        var player = user instanceof Player ? (Player) user : null;

        if (player == null) return new ItemStack(Items.GLASS_BOTTLE);
        if (player instanceof ServerPlayer serverPlayer) {

            ServerLevel spawnWorld = serverPlayer.getServer().getLevel(serverPlayer.getRespawnDimension());

            CriteriaTriggers.CONSUME_ITEM.trigger(serverPlayer, stack);

            var spawn = serverPlayer.getRespawnPosition();
            var destination = spawnWorld == null || spawn == null
                    ? Optional.<Vec3>empty()
                    : Player.findRespawnPositionAndUseSpawnBlock(spawnWorld, spawn, serverPlayer.getRespawnAngle(), true, false);
            if (destination.isEmpty()) {
                serverPlayer.displayClientMessage(Component.literal("No respawn point"), true);
                return stack;
            }
            Vec3 position = destination.get();
            serverPlayer.teleportTo(spawnWorld, position.x, position.y, position.z,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (stack.isEmpty()) {
                return new ItemStack(Items.GLASS_BOTTLE);
            } else {
                player.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE));
            }
        }

        return stack;
    }

}
