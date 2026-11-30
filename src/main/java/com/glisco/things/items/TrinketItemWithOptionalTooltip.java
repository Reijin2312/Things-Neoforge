package com.glisco.things.items;

import com.glisco.things.compat.curios.ThingsCurioItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.ArrayList;
import java.util.List;

public abstract class TrinketItemWithOptionalTooltip extends ThingsCurioItem implements ExtendableTooltipProvider {

    public TrinketItemWithOptionalTooltip(Properties settings) {
        super(settings);
    }

    @Override
    public String tooltipTranslationKey() {
        return this.getDescriptionId() + ".tooltip";
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltips, TooltipFlag tooltipType) {
        var extraData = new ArrayList<Component>();

        tryAppend(extraData);

        extraData.forEach(tooltips);
    }
}
