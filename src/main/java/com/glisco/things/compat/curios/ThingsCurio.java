package com.glisco.things.compat.curios;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;

public interface ThingsCurio extends ICurioItem {
    @Override
    default void curioTick(SlotContext slot, ItemStack stack) {
        tick(stack, slot, slot.entity());
    }

    @Override
    default void onEquip(SlotContext slot, ItemStack previous, ItemStack stack) {
        onEquip(stack, slot, slot.entity());
    }

    @Override
    default void onUnequip(SlotContext slot, ItemStack next, ItemStack stack) {
        onUnequip(stack, slot, slot.entity());
    }

    @Override
    default boolean canEquip(SlotContext slot, ItemStack stack) {
        return canEquip(stack, slot, slot.entity());
    }

    @Override
    default boolean canUnequip(SlotContext slot, ItemStack stack) {
        return canUnequip(stack, slot, slot.entity());
    }

    @Override
    default Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slot, Identifier id, ItemStack stack) {
        return getModifiers(stack, slot, slot.entity(), id);
    }

    default void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {}

    default void onEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {}

    default void onUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {}

    default boolean canEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        return true;
    }

    default boolean canUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        return true;
    }

    default Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotContext slot, LivingEntity entity, Identifier id) {
        return HashMultimap.create();
    }
}
