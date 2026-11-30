package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.google.common.collect.Multimap;
import net.minecraftforge.common.ForgeMod;
import top.theillusivec4.curios.api.SlotContext;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

public class ArmExtenderItem extends TrinketItemWithOptionalTooltip {
    private static final UUID REACH_MODIFIER_ID = UUID.fromString("0919CA5B-3771-48E9-86B7-E062AE0D709B");
    private static final UUID ATTACK_DISTANCE_MODIFIER_ID = UUID.fromString("DABEB32B-FAC1-48BA-A48D-A31B3B449FA2");

    public ArmExtenderItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getModifiers(ItemStack stack, SlotContext slot, LivingEntity entity, UUID uuid) {
        var map = super.getModifiers(stack, slot, entity, uuid);

        map.put(ForgeMod.BLOCK_REACH.get(),
            new AttributeModifier(REACH_MODIFIER_ID, "Trinket modifier", 2.0, AttributeModifier.Operation.ADDITION));
        map.put(ForgeMod.ENTITY_REACH.get(),
            new AttributeModifier(ATTACK_DISTANCE_MODIFIER_ID, "Trinket modifier", 2.0, AttributeModifier.Operation.ADDITION));

        return map;
    }
}
