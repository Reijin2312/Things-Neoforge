package com.glisco.things.misc;

import com.glisco.things.items.trinkets.AgglomerationItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.world.item.Items;

public final class AgglomerationContainsApple implements DataComponentPredicate {
    public static final Type<AgglomerationContainsApple> TYPE =
            new ConcreteType<>(MapCodec.unit(new AgglomerationContainsApple()).codec());

    private AgglomerationContainsApple() {}

    @Override
    public boolean matches(DataComponentGetter stack) {
        var contents = stack.get(AgglomerationItem.CONTENTS);
        return contents != null && contents.stream().anyMatch(item -> item.is(Items.APPLE));
    }
}
