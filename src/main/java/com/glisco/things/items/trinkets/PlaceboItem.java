package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;

public class PlaceboItem extends TrinketItemWithOptionalTooltip {

    public PlaceboItem() {
        super(new Item.Properties().stacksTo(1));
    }
}
