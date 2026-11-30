package com.glisco.things.misc;

import com.glisco.things.Things;
import com.google.gson.JsonObject;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class AnAmazinglyExpensiveMistakeCriterion extends SimpleCriterionTrigger<AnAmazinglyExpensiveMistakeCriterion.Conditions> {

    private static final ResourceLocation ID = Things.id("an_amazingly_expensive_mistake");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, conditions -> true);
    }

    @Override
    protected Conditions createInstance(JsonObject obj, ContextAwarePredicate playerPredicate, DeserializationContext predicateDeserializer) {
        return new Conditions();
    }

    public static class Conditions extends AbstractCriterionTriggerInstance {
        public Conditions() {
            super(ID, ContextAwarePredicate.ANY);
        }
    }
}
