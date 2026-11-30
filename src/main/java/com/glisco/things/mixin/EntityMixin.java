package com.glisco.things.mixin;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Shadow public float maxUpStep;

    @Shadow
    public abstract Vec3 position();

    @Shadow
    public abstract boolean isRemoved();

    @Shadow public Level level;

    @Shadow
    public abstract BlockPos blockPosition();

    @Shadow
    public abstract EntityType<?> getType();

    @Shadow
    public abstract double getX();

    @Shadow
    public abstract double getY();

    @Shadow
    public abstract double getZ();

    @Unique private boolean things$stepHeightBoosted = false;

    @Inject(method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"))
    private void boostStepHeight(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if (!((Object) this instanceof Player player)) return;
        if (!Things.sockData(player).jumpySocksEquipped) return;

        this.things$stepHeightBoosted = true;
        this.maxUpStep += .45f;
    }

    @Inject(method = "collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"))
    private void resetStepHeight(Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        if (!this.things$stepHeightBoosted) return;

        this.things$stepHeightBoosted = false;
        this.maxUpStep -= .45f;
    }

    @SuppressWarnings("ConstantConditions")
    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;lengthSqr()D", ordinal = 1), locals = LocalCapture.CAPTURE_FAILHARD)
    private void pistonCrushing(MoverType movementType, Vec3 movement, CallbackInfo ci, Vec3 vec3d) {
        if (!((Object) this instanceof ItemEntity itemEntity)) return;

        if (movementType != MoverType.PISTON) return;
        if (vec3d.lengthSqr() != 0) return;
        if (this.isRemoved()) return;

        final var thisItem = itemEntity.getItem().getItem();
        if (!Things.brokenWatchRecipe().contains(thisItem)) return;
        final var recipe = new ArrayList<>(Things.brokenWatchRecipe());

        recipe.remove(thisItem);
        int craftCount = itemEntity.getItem().getCount();

        final var items = this.level.getEntitiesOfClass(ItemEntity.class, new AABB(this.blockPosition()), ItemEntity::isAlive);
        final var craftingParticipants = new ArrayList<>(Collections.singleton(itemEntity));

        for (var item : items) {
            final var scrutinee = item.getItem();
            if (recipe.contains(scrutinee.getItem())) {
                recipe.remove(scrutinee.getItem());

                craftCount = Math.min(scrutinee.getCount(), craftCount);
                craftingParticipants.add(item);
            }
        }

        if (recipe.isEmpty()) {
            for (var item : craftingParticipants) {
                final var stack = item.getItem();
                stack.shrink(craftCount);

                if (stack.isEmpty()) item.discard();
            }

            for (int i = 0; i < craftCount; i++) {
                this.level.addFreshEntity(new ItemEntity(this.level, this.getX(), this.getY(), this.getZ(), ThingsItems.BROKEN_WATCH.getDefaultInstance()));
            }
        }
    }

}
