package com.glisco.things.items.trinkets;

import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import io.wispforest.accessories.api.components.AccessoriesDataComponents;
import io.wispforest.accessories.api.components.AccessoryItemAttributeModifiers;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ArmExtenderItem extends TrinketItemWithOptionalTooltip {

    public ArmExtenderItem() {
        super(new OwoItemSettings().maxCount(1)
                .component(
                        AccessoriesDataComponents.ATTRIBUTES,
                        AccessoryItemAttributeModifiers.builder()
                                .addForSlot(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(Things.id("arm_extender"), 2d, AttributeModifier.Operation.ADD_VALUE), "hand", false)
                                .addForSlot(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(Things.id("arm_extender"), 2d, AttributeModifier.Operation.ADD_VALUE), "hand", false)
                                .build())
        );
    }
}
