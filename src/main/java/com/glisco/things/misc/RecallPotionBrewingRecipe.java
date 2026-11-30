package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.conditions.ICondition;

public final class RecallPotionBrewingRecipe extends BrewingRecipe {
    public static final RecipeSerializer<BrewingRecipe> SERIALIZER = new RecipeSerializer<>(
            MapCodec.unit(RecallPotionBrewingRecipe::new),
            StreamCodec.of((buffer, recipe) -> {}, buffer -> new RecallPotionBrewingRecipe()));

    public RecallPotionBrewingRecipe() {
        super(PotionIngredient.of(Items.POTION, PotionsPredicate.ofPotion(Potions.AWKWARD)),
                PotionIngredient.of(java.util.Objects.requireNonNullElse(Things.recallPotionIngredient(), Items.BARRIER)),
                new ItemStackTemplate(ThingsItems.RECALL_POTION));
    }

    @Override
    public RecipeSerializer<BrewingRecipe> getSerializer() { return SERIALIZER; }

    public record Enabled() implements ICondition {
        public static final MapCodec<Enabled> CODEC = MapCodec.unit(new Enabled());

        @Override public boolean test(IContext context) { return Things.recallPotionIngredient() != null; }
        @Override public MapCodec<Enabled> codec() { return CODEC; }
    }
}
