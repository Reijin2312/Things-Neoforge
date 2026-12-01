package com.glisco.things.client;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

import java.util.Set;

public class DisplacementTomeScreen extends AbstractContainerScreen<DisplacementTomeScreenHandler> {
    private static final Identifier BACKGROUND = Things.id("textures/gui/displacement_tome.png");
    private static final String TRANSLATION = "gui.things.displacement_tome.";
    private final Inventory inventory;

    public DisplacementTomeScreen(DisplacementTomeScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 147, 166);
        this.inventory = inventory;
    }

    @Override
    protected void init() {
        super.init();
        var tome = menu.getBook();
        if (tome.isEmpty()) return;
        Set<String> targets = tome.get(DisplacementTomeItem.TARGETS).keySet();
        int row = topPos + 24;
        for (String target : targets.stream().sorted().limit(8).toList()) {
            int y = row;
            addRenderableWidget(Button.builder(Component.literal(target), button -> menu.requestTeleport(target))
                    .bounds(leftPos + 13, y, 103, 14).build());
            addRenderableWidget(Button.builder(Component.translatable(TRANSLATION + "edit_hint"),
                    button -> openEditor(targets, target)).bounds(leftPos + 117, y, 16, 14).build());
            row += 15;
        }
        Button create = addRenderableWidget(Button.builder(Component.translatable(TRANSLATION + "create"),
                button -> openEditor(targets, null)).bounds(leftPos + 43, topPos + 145, 60, 15).build());
        create.active = targets.size() < 8 && inventory.hasAnyOf(Set.of(ThingsItems.DISPLACEMENT_PAGE));
        if (!create.active) create.setTooltip(Tooltip.create(Component.translatable(TRANSLATION + "no_pages")));
    }

    private void openEditor(Set<String> targets, String target) {
        rebuildWidgets();
        int x = Math.max(3, leftPos + (imageWidth - 122) / 2);
        int y = topPos + 63;
        EditBox name = new EditBox(font, x, y, 122, 20,
                Component.translatable(TRANSLATION + (target == null ? "create" : "rename")));
        name.setMaxLength(64);
        if (target != null) name.setValue(target);
        var submit = addRenderableWidget(Button.builder(Component.translatable(TRANSLATION + (target == null ? "create" : "rename")),
                button -> {
                    if (target == null) menu.addPoint(name.getValue());
                    else menu.renamePoint(target + ":" + name.getValue());
                }).bounds(x, y + 22, target == null ? 122 : 60, 18).build());
        if (target != null) {
            addRenderableWidget(Button.builder(Component.translatable(TRANSLATION + "delete"),
                    button -> menu.deletePoint(target)).bounds(x + 62, y + 22, 60, 18).build());
        }
        submit.active = false;
        name.setResponder(value -> submit.active = !value.isBlank() && value.indexOf(':') < 0 && !targets.contains(value));
        addRenderableWidget(name);
        setInitialFocus(name);
    }

    public void refresh() {
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        extractTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos,
                0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.centeredText(font, Component.translatable(TRANSLATION + "charges",
                menu.getBook().getOrDefault(DisplacementTomeItem.FUEL, 0)), imageWidth / 2, 11, 0xFFF4E7FA);
    }
}
