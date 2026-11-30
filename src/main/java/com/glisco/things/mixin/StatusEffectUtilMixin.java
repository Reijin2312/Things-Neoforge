package com.glisco.things.mixin;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.misc.ExtendedStatusEffectInstance;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEffectUtil.class)
public class StatusEffectUtilMixin {

    @Unique
    private static final ThreadLocal<LivingEntity> cachedEntity = new ThreadLocal<>();

    @Inject(method = "hasDigSpeed", at = @At("HEAD"), cancellable = true)
    private static void hasMomentum(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.hasEffect(Things.MOMENTUM)) cir.setReturnValue(true);
    }

    @Inject(method = "getDigSpeedAmplification", at = @At("HEAD"))
    private static void storeEntity(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        cachedEntity.set(entity);
    }

    @ModifyVariable(method = "getDigSpeedAmplification", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z", ordinal = 1), ordinal = 0)
    private static int getMomentumAmplifier(int i) {
        LivingEntity entity = cachedEntity.get();

        if (entity.hasEffect(Things.MOMENTUM)) {
            i += entity.getEffect(Things.MOMENTUM).getAmplifier();
            if (entity.hasEffect(MobEffects.DIG_SPEED) && i == 0) i++;
        }
        cachedEntity.set(null);
        return i;
    }

    @ModifyVariable(method = "formatDuration", at = @At(value = "HEAD"), argsOnly = true)
    private static float extendTime(float multiplier, MobEffectInstance instance, float unused) {
        var entity = ((ExtendedStatusEffectInstance) instance).things$getAttachedEntity();
        if (entity != null && Things.hasTrinket(entity, ThingsItems.BROKEN_WATCH)) {
            return multiplier * 1.5F;
        } else {
            return multiplier;
        }
    }
}
