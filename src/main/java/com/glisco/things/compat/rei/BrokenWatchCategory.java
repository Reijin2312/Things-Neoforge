package com.glisco.things.compat.rei;

import com.glisco.things.items.ThingsItems;
import me.shedaniel.math.Rectangle;
import me.shedaniel.math.Point;
import java.util.ArrayList;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Blocks;
import java.util.List;

public class BrokenWatchCategory implements DisplayCategory<BrokenWatchDisplay> {

    @Override
    public List<Widget> setupDisplay(BrokenWatchDisplay display, Rectangle bounds) {
        var widgets = new ArrayList<Widget>();
        widgets.add(Widgets.createRecipeBase(bounds));
        int x = bounds.getCenterX();
        int y = bounds.getCenterY();
        for (int i = 0; i < display.getInputEntries().size(); i++) {
            widgets.add(Widgets.createSlot(new Point(x - 65, y - 27 + i * 19))
                    .entries(display.getInputEntries().get(i)).markInput());
        }
        widgets.add(Widgets.createArrow(new Point(x - 42, y - 8)));
        widgets.add(Widgets.createSlot(new Point(x - 7, y - 19)).entry(EntryStacks.of(Blocks.PISTON)).disableBackground());
        widgets.add(Widgets.createSlot(new Point(x - 7, y + 2)).entry(EntryStacks.of(Blocks.SMOOTH_STONE)).disableBackground());
        widgets.add(Widgets.createArrow(new Point(x + 12, y - 8)));
        widgets.add(Widgets.createSlot(new Point(x + 45, y - 8))
                .entries(display.getOutputEntries().get(0)).markOutput());
        return widgets;
    }

    @Override
    public int getDisplayHeight() {
        return 80;
    }

    @Override
    public CategoryIdentifier<? extends BrokenWatchDisplay> getCategoryIdentifier() {
        return ThingsPlugin.BROKEN_WATCH_CATEGORY;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("category.things.broken_watch");
    }

    @Override
    public Renderer getIcon() {
        return EntryStacks.of(ThingsItems.BROKEN_WATCH);
    }
}
