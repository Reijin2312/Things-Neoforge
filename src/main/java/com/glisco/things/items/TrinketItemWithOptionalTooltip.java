package com.glisco.things.items;

import com.glisco.things.compat.curios.ThingsCurioItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class TrinketItemWithOptionalTooltip extends ThingsCurioItem implements ExtendableTooltipProvider {

    public TrinketItemWithOptionalTooltip(net.minecraft.world.item.Item.Properties settings) {
        super(settings);
    }

    @Override
    public String tooltipTranslationKey() {
        return this.getDescriptionId() + ".tooltip";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        tryAppend(tooltip);
    }
}
