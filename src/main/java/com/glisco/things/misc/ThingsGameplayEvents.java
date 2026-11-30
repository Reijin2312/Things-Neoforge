package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.compat.curios.ThingsEquipment;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Things.MOD_ID)
public final class ThingsGameplayEvents {
    private ThingsGameplayEvents() {}

    @SubscribeEvent
    public static void onDamage(LivingHurtEvent event) {
        if (!event.getSource().is(DamageTypes.FLY_INTO_WALL)) return;
        if (ThingsEquipment.equipped(event.getEntity(), ThingsItems.SHOCK_ABSORBER)) {
            event.setAmount(event.getAmount() / 4);
        }
    }

    @SubscribeEvent
    public static void onConsume(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        if (!event.getItem().is(Items.POISONOUS_POTATO)) return;
        if (!ThingsEquipment.equipped(player, ThingsItems.LUCK_OF_THE_IRISH)) return;
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 0));
        player.removeEffect(MobEffects.POISON);
    }
}
