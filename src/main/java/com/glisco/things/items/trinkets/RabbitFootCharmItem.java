package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class RabbitFootCharmItem extends TrinketItemWithOptionalTooltip {

    public RabbitFootCharmItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 5, 1, true, false, true));
    }
}