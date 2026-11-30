package com.glisco.things.mixin;

import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.misc.ExtendedStatusEffectInstance;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.registries.BuiltInRegistries;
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
public abstract class StatusEffectUtilMixin {

    @Inject(method = "hasDigSpeed", at = @At("HEAD"), cancellable = true)
    private static void hasMomentum(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Things.MOMENTUM))) cir.setReturnValue(true);
    }

    @ModifyVariable(method = "getDigSpeedAmplification", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z", ordinal = 1), ordinal = 0)
    private static int getMomentumAmplifier(int i, @Local(argsOnly = true) LivingEntity entity) {
        if (entity.hasEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Things.MOMENTUM))) {
            i += entity.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Things.MOMENTUM)).getAmplifier();
            if (entity.hasEffect(MobEffects.HASTE) && i == 0) i++;
        }

        return i;
    }

    @ModifyVariable(method = "formatDuration", at = @At(value = "HEAD"), argsOnly = true, ordinal = 0)
    private static float extendTime(float multiplier, MobEffectInstance instance) {
        var entity = ((ExtendedStatusEffectInstance) instance).things$getAttachedEntity();

        if (entity != null) {

            if(ThingsEquipment.equipped(entity, ThingsItems.BROKEN_WATCH)) return multiplier * 1.5F;
        }

        return multiplier;
    }
}
