package com.glisco.things.misc;

import com.glisco.things.Things;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

public record AgglomerationCondition() implements ICondition {
    public static final MapCodec<AgglomerationCondition> CODEC = MapCodec.unit(AgglomerationCondition::new);

    @Override
    public boolean test(IContext context) {
        return Things.CONFIG.enableAgglomeration();
    }

    @Override
    public MapCodec<AgglomerationCondition> codec() {
        return CODEC;
    }
}
