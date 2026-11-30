package com.glisco.things.items.generic;

import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.Things;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public class ItemMagnetItem extends Item {

    private static final int USE_COST = 50;
    private static final int MAX_CHARGE = 200;

    private final String CHARGE = "Charge";

    public ItemMagnetItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        var stack = user.getItemInHand(hand);
        if (LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) < USE_COST) return InteractionResultHolder.pass(stack);

        var teleportedItems = new HashSet<>();
        boolean blue = true;

        for (double i = 2; i < 10; i += 0.15) {
            var result = user.pick(i, 0, false);

            if (world.isClientSide) {
                blue = !blue;
                var particle = new DustParticleOptions(new Vector3f(blue ? 0.5f : 1, 0, blue ? 1 : 0.5f), 1);
                world.addParticle(particle, result.getLocation().x, result.getLocation().y, result.getLocation().z, 0, 0, 0);

                if (i > 9.5) {
                    displayTerminator(world, result.getLocation(), 0.65);
                }
            }

            if (!result.getType().equals(HitResult.Type.MISS)) {

                if (world.isClientSide) {
                    HitResult terminatorPosition = user.pick(i - 0.75, 0, false);
                    displayTerminator(world, terminatorPosition.getLocation(), 0.25);
                }

                break;
            }

            double radius = 1.25 + (LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) / (double) MAX_CHARGE) * 2;
            Vec3 box1 = result.getLocation().add(-radius, -radius, -radius);
            Vec3 box2 = result.getLocation().add(radius, radius, radius);

            for (var item : world.getEntitiesOfClass(ItemEntity.class, new AABB(box1, box2))) {
                if (!teleportedItems.add(item)) continue;

                if (world.isClientSide) {
                    spawnParticles(ParticleTypes.POOF, world, item.position().add(0, .35, 0), .1, 2);
                } else {
                    item.absMoveTo(user.getX(), user.getY(), user.getZ());
                    item.setNoGravity(true);
                    item.setDeltaMovement(Vec3.ZERO);
                    item.setPickUpDelay(0);
                }
            }
        }

        user.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.125f, 2);
        LegacyItemData.put(stack, CHARGE, LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) - USE_COST);

        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip", LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE)));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        if (LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) >= MAX_CHARGE) return;
        int energy = LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE);
        LegacyItemData.put(stack, CHARGE, Math.min(energy + 1 + energy / 80, MAX_CHARGE));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) < MAX_CHARGE;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return (int) (13 * (LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) / (float) MAX_CHARGE));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float energy = LegacyItemData.getInt(stack, CHARGE, MAX_CHARGE) / (float) MAX_CHARGE;

        int r = (int) (100 + 155 * (1 - energy));
        int b = (int) (127 + 128 * energy);

        return r << 16 | b;
    }

    @OnlyIn(Dist.CLIENT)
    private static void displayTerminator(Level world, Vec3 at, double spread) {
        spawnParticles(ParticleTypes.WITCH, world, at, spread, 5);
    }

    @OnlyIn(Dist.CLIENT)
    private static void spawnParticles(ParticleOptions particle, Level world, Vec3 position, double spread, int count) {
        var random = world.getRandom();
        for (int index = 0; index < count; index++) {
            world.addParticle(particle, position.x + (random.nextDouble() * 2 - 1) * spread,
                    position.y + (random.nextDouble() * 2 - 1) * spread,
                    position.z + (random.nextDouble() * 2 - 1) * spread, 0, 0, 0);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }
}
