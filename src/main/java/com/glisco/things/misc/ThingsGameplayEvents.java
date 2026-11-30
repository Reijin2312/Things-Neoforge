package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.items.ThingsItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;

@EventBusSubscriber(modid = Things.MOD_ID)
public final class ThingsGameplayEvents {
    private ThingsGameplayEvents() {}

    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FLY_INTO_WALL)
                && ThingsEquipment.equipped(event.getEntity(), ThingsItems.SHOCK_ABSORBER)) {
            event.setAmount(event.getAmount() / 4);
        }
    }

    @SubscribeEvent
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        var wearer = event.getEntity();
        var shield = wearer.getUseItem();
        if (!event.getBlocked() || event.getBlockedDamage() <= 0 || !shield.is(Things.ENCHANTABLE_WITH_RETRIBUTION)) return;
        wearer.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Things.RETRIBUTION).ifPresent(retribution -> {
            if (shield.getEnchantments().getLevel(retribution) > 0) wearer.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 40, 0));
        });
    }

    @SubscribeEvent
    public static void onConsume(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) return;
        var item = event.getItem();
        if (item.is(Items.POISONOUS_POTATO) && ThingsEquipment.equipped(player, ThingsItems.LUCK_OF_THE_IRISH)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 0));
            player.removeEffect(MobEffects.POISON);
        }
        if (item.getItem() instanceof PotionItem && ThingsEquipment.equipped(player, ThingsItems.PLACEBO)
                && player.getRandom().nextDouble() <= .75) {
            event.setResultStack(item.copy());
        }
    }
}
