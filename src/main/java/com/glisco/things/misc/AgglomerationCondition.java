package com.glisco.things.misc;

import com.glisco.things.Things;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

public record AgglomerationCondition() implements ICondition {
    private static final ResourceLocation ID = Things.id("agglomeration_enabled");
    public static final IConditionSerializer<AgglomerationCondition> SERIALIZER = new IConditionSerializer<>() {
        @Override
        public void write(JsonObject json, AgglomerationCondition condition) {}

        @Override
        public AgglomerationCondition read(JsonObject json) {
            return new AgglomerationCondition();
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    };

    @Override
    public boolean test(IContext context) {
        return Things.CONFIG.enableAgglomeration();
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }
}
