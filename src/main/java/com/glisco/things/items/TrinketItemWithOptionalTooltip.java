package com.glisco.things.items;

import io.wispforest.accessories.api.AccessoryItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.ArrayList;
import java.util.List;

public abstract class TrinketItemWithOptionalTooltip extends AccessoryItem implements ExtendableTooltipProvider {

    public TrinketItemWithOptionalTooltip(Properties settings) {
        super(settings);
    }

    @Override
    public String tooltipTranslationKey() {
        return this.getDescriptionId() + ".tooltip";
    }

    @Override
    public void getExtraTooltip(ItemStack stack, List<Component> tooltips, TooltipContext tooltipContext, TooltipFlag tooltipType) {
        var extraData = new ArrayList<Component>();

        tryAppend(extraData);

        tooltips.addAll(0, extraData);
    }
}
