package com.glisco.things.text;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

public record AgglomerationTooltipComponent(AgglomerationTooltipData data) implements ClientTooltipComponent {
    @Override
    public int getHeight(Font font) { return 17; }

    @Override
    public int getWidth(Font font) {
        return font.width(data.beginningText()) + 18 + font.width(data.endText());
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
        int itemX = x + font.width(data.beginningText());
        graphics.drawString(font, data.beginningText(), x, y + 4, -1);
        graphics.renderFakeItem(data.stack(), itemX, y);
        graphics.drawString(font, data.endText(), itemX + 18, y + 4, -1);
    }
}
