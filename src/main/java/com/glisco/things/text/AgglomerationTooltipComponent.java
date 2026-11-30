package com.glisco.things.text;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

public record AgglomerationTooltipComponent(AgglomerationTooltipData data) implements ClientTooltipComponent {
    @Override
    public int getHeight(Font font) { return 17; }

    @Override
    public int getWidth(Font font) {
        return font.width(data.beginningText()) + 18 + font.width(data.endText());
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int itemX = x + font.width(data.beginningText());
        graphics.text(font, data.beginningText(), x, y + 4, -1);
        graphics.fakeItem(data.stack(), itemX, y);
        graphics.text(font, data.endText(), itemX + 18, y + 4, -1);
    }
}
