package com.glisco.things.mixin;

import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.misc.ExtendedStatusEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> type, Level world) {
        super(type, world);
    }

    @Inject(method = "blockUsingShield", at = @At("HEAD"))
    public void onShieldHit(LivingEntity attacker, CallbackInfo ci) {

        LivingEntity user = (LivingEntity) (Object) this;

        if (!Things.isShield(user.getUseItem())) return;
        if (!EnchantmentHelper.deserializeEnchantments(user.getUseItem().getEnchantmentTags()).containsKey(Things.RETRIBUTION)) return;
        user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0));
    }

    @Inject(method = "isDamageSourceBlocked", at = @At("RETURN"))
    public void onShieldBlock(DamageSource source, CallbackInfoReturnable<Boolean> cir) {

        if (!cir.getReturnValue()) return;

        LivingEntity user = (LivingEntity) (Object) this;

        if (!Things.isShield(user.getUseItem())) return;
        if (!EnchantmentHelper.deserializeEnchantments(user.getUseItem().getEnchantmentTags()).containsKey(Things.RETRIBUTION)) return;
        user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0));
    }

    @SuppressWarnings("InvalidInjectorMethodSignature")
    @ModifyVariable(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/world/effect/MobEffect;)Z", ordinal = 1), ordinal = 1)
    public float waxGlandWater(float j) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return j;

        if (!ThingsEquipment.equipped(player, ThingsItems.ENCHANTED_WAX_GLAND)) return j;

        return j * Things.CONFIG.waxGlandMultiplier();
    }

    @ModifyArg(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V"))
    public float waxGlandLava(float speed) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (!(entity instanceof Player player)) return speed;

        if (ThingsEquipment.equipped(player, ThingsItems.ENCHANTED_WAX_GLAND) && ThingsEquipment.equipped(player, ThingsItems.HADES_CRYSTAL)) {
            int depthStrider = EnchantmentHelper.getDepthStrider(player);
            return 0.0175f * Things.CONFIG.waxGlandMultiplier() + 0.1f * depthStrider;
        }

        return speed;
    }

    @SuppressWarnings("InvalidInjectorMethodSignature")
    @ModifyVariable(method = "causeFallDamage", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/world/entity/LivingEntity;calculateFallDamage(FF)I"))
    private int decreaseFallDamage(int originalFallDamage) {
        if (ThingsEquipment.equipped((LivingEntity) (Object) this, ThingsItems.SHOCK_ABSORBER)) {
            return originalFallDamage - (int) Math.min(16, originalFallDamage * 0.20f);
        } else {
            return originalFallDamage;
        }
    }

    @ModifyArg(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private float decreaseKineticDamage(DamageSource source, float damage) {
        if (source.type() != this.level().damageSources().flyIntoWall().type())
            return damage;

        if (ThingsEquipment.equipped((LivingEntity) (Object) this, ThingsItems.SHOCK_ABSORBER)) {
            return damage / 4;
        } else {
            return damage;
        }
    }

    @ModifyArg(method = "readAdditionalSaveData", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"), index = 1)
    private Object attachPlayerToEffect(Object effect) {
        ((ExtendedStatusEffectInstance) effect).things$setAttachedEntity((LivingEntity) (Object) this);

        return effect;
    }

    @Inject(method = "onEffectAdded", at = @At("HEAD"))
    private void attachPlayerToEffect(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        ((ExtendedStatusEffectInstance) effect).things$setAttachedEntity((LivingEntity) (Object) this);
    }

    @Inject(method = "onEffectUpdated", at = @At("HEAD"))
    private void attachPlayerToEffect(MobEffectInstance effect, boolean reapplyEffect, Entity source, CallbackInfo ci) {
        ((ExtendedStatusEffectInstance) effect).things$setAttachedEntity((LivingEntity) (Object) this);
    }
}
