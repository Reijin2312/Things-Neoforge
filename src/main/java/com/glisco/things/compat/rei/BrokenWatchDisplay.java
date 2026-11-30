package com.glisco.things.compat.rei;

import com.glisco.things.items.ThingsItems;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import net.minecraft.world.item.Items;
import java.util.List;

public class BrokenWatchDisplay implements Display {

    private final List<EntryIngredient> inputs = List.of(
            EntryIngredients.of(Items.LEATHER),
            EntryIngredients.of(Items.CLOCK),
            EntryIngredients.of(ThingsItems.GLEAMING_COMPOUND)
    );

    private final List<EntryIngredient> outputs = List.of(EntryIngredients.of(ThingsItems.BROKEN_WATCH));

    @Override
    public java.util.Optional<net.minecraft.resources.Identifier> getDisplayLocation() {
        return java.util.Optional.empty();
    }

    private static final me.shedaniel.rei.api.common.display.DisplaySerializer<BrokenWatchDisplay> SERIALIZER =
            me.shedaniel.rei.api.common.display.DisplaySerializer.of(
                    com.mojang.serialization.MapCodec.unit(BrokenWatchDisplay::new),
                    net.minecraft.network.codec.StreamCodec.unit(new BrokenWatchDisplay()));

    @Override
    public me.shedaniel.rei.api.common.display.DisplaySerializer<BrokenWatchDisplay> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public List<EntryIngredient> getInputEntries() {
        return this.inputs;
    }

    @Override
    public List<EntryIngredient> getOutputEntries() {
        return this.outputs;
    }

    @Override
    public CategoryIdentifier<?> getCategoryIdentifier() {
        return ThingsPlugin.BROKEN_WATCH_CATEGORY;
    }
}
