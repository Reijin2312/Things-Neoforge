package com.glisco.things.misc;

import com.mojang.serialization.Codec;
import io.wispforest.accessories.impl.AccessoryNestUtils;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AgglomerationContainsApple implements ItemSubPredicate {
    public static final Type<AgglomerationContainsApple> TYPE =
            new Type<>(Codec.unit(new AgglomerationContainsApple()));

    private AgglomerationContainsApple() {}

    @Override
    public boolean matches(ItemStack stack) {
        var contents = AccessoryNestUtils.getData(stack);
        return contents != null && contents.accessories().stream().anyMatch(item -> item.is(Items.APPLE));
    }
}
