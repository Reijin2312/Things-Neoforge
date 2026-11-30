package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import io.wispforest.accessories.api.AccessoriesCapability;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = Things.MOD_ID)
public final class ThingsGameplayEvents {
    private ThingsGameplayEvents() {}

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypes.FLY_INTO_WALL)) return;
        var capability = AccessoriesCapability.get(event.getEntity());
        if (capability != null && capability.isEquipped(ThingsItems.SHOCK_ABSORBER)) {
            event.setAmount(event.getAmount() / 4);
        }
    }

    @SubscribeEvent
    public static void onConsume(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (!event.getItem().is(Items.POISONOUS_POTATO)) return;
        var capability = AccessoriesCapability.get(player);
        if (capability == null || !capability.isEquipped(ThingsItems.LUCK_OF_THE_IRISH)) return;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 0));
        player.removeEffect(MobEffects.POISON);
    }
}
