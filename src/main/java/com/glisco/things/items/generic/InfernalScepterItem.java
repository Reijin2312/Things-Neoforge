package com.glisco.things.items.generic;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.ItemWithExtendableTooltip;
import java.util.Collections;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class InfernalScepterItem extends ItemWithExtendableTooltip {

    public InfernalScepterItem(Item.Properties properties) {
        super(properties.stacksTo(1).durability(Things.CONFIG.infernalScepterDurability()).fireResistant());
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (!user.getInventory().hasAnyOf(Collections.singleton(Items.FIRE_CHARGE)))
            return InteractionResult.FAIL;
        user.startUsingItem(hand);
        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
        if (!(user instanceof Player player)) return false;
        if (72000 - remainingUseTicks < 20) return false;

        final var inventory = player.getInventory();
        if (!inventory.hasAnyOf(Collections.singleton(Items.FIRE_CHARGE))) return false;

        if (!world.isClientSide()) {
            Vec3 vec3d = player.getViewVector(0.0F);
            double vX = (player.getX() + vec3d.x * 4.0D) - player.getX();
            double vY = (player.getY() + vec3d.y * 4.0D) - player.getY();
            double vZ = (player.getZ() + vec3d.z * 4.0D) - player.getZ();

            LargeFireball fireball = new LargeFireball(world, user, new Vec3(vX, vY, vZ), 3);
            fireball.setPos(player.getX() + vec3d.x * 2.0D, player.getEyeY() - 1, player.getZ() + vec3d.z * 2.0D);
            world.addFreshEntity(fireball);
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1, 1);

            stack.hurtAndBreak(1, user, user.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
        }

        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            final var ammoStack = inventory.getItem(slot);

            if (ammoStack.is(Items.FIRE_CHARGE)) {
                ammoStack.shrink(1);
                break;
            }
        }
        return true;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return 72000;
    }
}
