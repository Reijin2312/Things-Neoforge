package com.glisco.things.client;

import com.glisco.things.misc.ThingsConfig;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class ThingsConfigScreen extends Screen {
    private static final String PREFIX = "text.config.things.";
    private final Screen parent;
    private final JsonObject settings = ThingsConfig.readOptions();
    private final List<Option> options = new ArrayList<>();
    private int page;

    public ThingsConfigScreen(Screen parent) {
        super(Component.translatable(PREFIX + "title"));
        this.parent = parent;
        addOptions(settings, "");
    }

    private record Option(JsonObject group, String key, String name) {
        private JsonPrimitive value() { return group.getAsJsonPrimitive(key); }
    }

    private void addOptions(JsonObject group, String prefix) {
        for (var entry : group.entrySet()) {
            String name = prefix + entry.getKey();
            if (entry.getValue().isJsonObject()) addOptions(entry.getValue().getAsJsonObject(), name + ".");
            else if (entry.getValue().isJsonPrimitive()) options.add(new Option(group, entry.getKey(), name));
        }
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(290, width - 12);
        int left = (width - panelWidth) / 2;
        int rows = Math.max(1, (height - 82) / 24);
        int pageCount = Math.max(1, (options.size() + rows - 1) / rows);
        page = Math.min(page, pageCount - 1);
        addRenderableWidget(new StringWidget(left, 8, panelWidth, 14, getTitle(), font));
        var error = new StringWidget(left, height - 33, panelWidth, 12,
                Component.translatable(PREFIX + "restart_tip"), font);
        addRenderableWidget(error);
        for (int i = 0; i < rows && page * rows + i < options.size(); i++) {
            var option = options.get(page * rows + i);
            var label = Component.translatable(PREFIX + "option." + option.name);
            var value = option.value();
            int y = 28 + i * 24;
            addRenderableWidget(new StringWidget(left, y, panelWidth - 80, 20, label, font));
            int valueX = left + panelWidth - 76;
            if (value.isBoolean()) {
                addRenderableWidget(Button.builder(toggleLabel(value.getAsBoolean()), button -> {
                    boolean next = !option.value().getAsBoolean();
                    option.group.addProperty(option.key, next);
                    button.setMessage(toggleLabel(next));
                }).bounds(valueX, y, 76, 20).build());
            } else {
                var field = new EditBox(font, valueX, y, 76, 20, label);
                field.setMaxLength(120);
                field.setValue(value.getAsString());
                field.setResponder(text -> {
                    if (value.isNumber()) {
                        try {
                            var number = new BigDecimal(text);
                            if (value.getAsString().matches("-?[0-9]+")) number.intValueExact();
                            if (!Float.isFinite(number.floatValue())) return;
                            option.group.addProperty(option.key, number);
                            field.setTextColor(0xFFFFFF);
                        } catch (NumberFormatException | ArithmeticException problem) {
                            field.setTextColor(0xFF6060);
                        }
                    } else {
                        option.group.addProperty(option.key, text);
                    }
                });
                addRenderableWidget(field);
            }
        }

        Button back = addRenderableWidget(Button.builder(Component.literal("<"), button -> changePage(-1))
                .bounds(left, height - 55, 24, 20).build());
        back.active = page > 0;
        Button forward = addRenderableWidget(Button.builder(Component.literal(">"), button -> changePage(1))
                .bounds(left + panelWidth - 24, height - 55, 24, 20).build());
        forward.active = page + 1 < pageCount;
        addRenderableWidget(new StringWidget(left + 28, height - 55, panelWidth - 56, 20,
                Component.literal((page + 1) + " / " + pageCount), font));

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(left, height - 22, panelWidth / 2 - 2, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            try {
                ThingsConfig.saveOptions(settings);
                onClose();
            } catch (IOException failure) {
                com.mojang.logging.LogUtils.getLogger().warn("Could not save Things config", failure);
                button.setMessage(Component.translatable(PREFIX + "save_error"));
            }
        }).bounds(left + panelWidth / 2 + 2, height - 22, panelWidth / 2 - 2, 20).build());
    }

    private void changePage(int delta) {
        page += delta;
        rebuildWidgets();
    }

    private static Component toggleLabel(boolean value) {
        return value ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
