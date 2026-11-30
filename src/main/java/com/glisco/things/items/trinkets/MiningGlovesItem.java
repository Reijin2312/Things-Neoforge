package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;

public class MiningGlovesItem extends TrinketItemWithOptionalTooltip {

    public MiningGlovesItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void tick(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        if (!(reference.entity() instanceof ServerPlayer player)) return;

        player.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(Things.MOMENTUM), 5,
                Things.CONFIG.effectLevels.miningGloveMomentum() - 1, true, false, true));
    }
}