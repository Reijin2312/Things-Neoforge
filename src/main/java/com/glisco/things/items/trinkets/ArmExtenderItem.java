package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ArmExtenderItem extends TrinketItemWithOptionalTooltip {

    public ArmExtenderItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, AttributeModifier>
            getModifiers(net.minecraft.world.item.ItemStack stack, top.theillusivec4.curios.api.SlotContext slot,
                         net.minecraft.world.entity.LivingEntity entity, net.minecraft.resources.Identifier id) {
        var modifiers = super.getModifiers(stack, slot, entity, id);
        var reach = new AttributeModifier(id, 2, AttributeModifier.Operation.ADD_VALUE);
        modifiers.put(Attributes.BLOCK_INTERACTION_RANGE, reach);
        modifiers.put(Attributes.ENTITY_INTERACTION_RANGE, reach);
        return modifiers;
    }
}
