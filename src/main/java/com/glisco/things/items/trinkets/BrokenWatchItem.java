package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;

public class BrokenWatchItem extends TrinketItemWithOptionalTooltip {
    public BrokenWatchItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }
}
