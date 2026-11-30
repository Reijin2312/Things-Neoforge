package com.glisco.things.client;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import io.wispforest.owo.ops.TextOps;
import io.wispforest.owo.ui.base.BaseUIModelHandledScreen;
import io.wispforest.owo.ui.base.BaseUIModelScreen;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.Component;
import io.wispforest.owo.ui.core.CursorStyle;
import io.wispforest.owo.ui.core.Positioning;
import io.wispforest.owo.ui.util.UISounds;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import io.wispforest.owo.ui.core.ParentComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class DisplacementTomeScreen extends BaseUIModelHandledScreen<FlowLayout, DisplacementTomeScreenHandler> {

    private final Inventory inventory;

    protected DisplacementTomeScreen(DisplacementTomeScreenHandler handler, Inventory inventory, net.minecraft.network.chat.Component title) {
//        super(handler, inventory, title, FlowLayout.class, BaseUIModelScreen.DataSource.file("../src/main/resources/assets/things/owo_ui/displacement_tome.xml"));
        super(handler, inventory, title, FlowLayout.class, BaseUIModelScreen.DataSource.asset(Things.id("displacement_tome")));
        this.inventory = inventory;
    }

    @Override
    protected void init() {
        this.uiAdapter = null;
        super.init();
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    protected void build(FlowLayout rootComponent) {
        var book = this.menu.getBook();
        if (book == ItemStack.EMPTY) return;

        var buttonContainer = rootComponent.childById(FlowLayout.class, "button-container");
        var floatingAnchor = rootComponent.childById(FlowLayout.class, "floating-anchor");

        rootComponent.childById(LabelComponent.class, "charge-label").text(net.minecraft.network.chat.Component.translatable("gui.things.displacement_tome.charges", book.get(DisplacementTomeItem.FUEL)));

        var targets = new HashSet<String>();

        var newButton = widget(rootComponent, ButtonComponent.class, "new-button");
        newButton.active = inventory.hasAnyOf(Set.of(ThingsItems.DISPLACEMENT_PAGE)) && book.get(DisplacementTomeItem.TARGETS).size() < 8;
        if (!newButton.active) newButton.setTooltip(net.minecraft.client.gui.components.Tooltip.create(net.minecraft.network.chat.Component.translatable("gui.things.displacement_tome.no_pages")));

        newButton.onPress((ButtonComponent button) -> {
            var floating = this.model.expandTemplate(FlowLayout.class, "create-box", Map.of("text", ""));
            var createButton = widget(floating, ButtonComponent.class, "create-button");
            var createBox = widget(floating, EditBox.class, "text-field");

            createBox.setResponder(s -> createButton.active = !s.isBlank() && !targets.contains(s));
            createButton.onPress(b -> this.menu.addPoint(createBox.getValue()));

            this.clearAnchor(floatingAnchor);

            if (buttonContainer.children().isEmpty()) {
                var background = rootComponent.childById(Component.class, "background");
                floatingAnchor.positioning(Positioning.absolute(background.x() + 149, background.y() + 18));
            } else {
                var lastButton = buttonContainer.children().get(buttonContainer.children().size() - 1);
                floatingAnchor.positioning(Positioning.absolute(lastButton.x() + lastButton.width() + 10, lastButton.y() + lastButton.height()));
            }
            floatingAnchor.child(floating);
        });

        for (var target : book.get(DisplacementTomeItem.TARGETS).keySet()) {
            targets.add(target);

            var teleportComponent = this.model.expandTemplate(FlowLayout.class, "teleport-button", Map.of());
            var teleportButton = widget(teleportComponent, ButtonComponent.class, "teleport-button");
            var editLabel = teleportComponent.childById(LabelComponent.class, "edit-label");

            teleportButton.setMessage(TextOps.withColor(target, 0x0096FF));
            buttonContainer.child(teleportComponent);

            teleportComponent.mouseEnter().subscribe(() -> editLabel.positioning(editLabel.positioning().get().withX(98)));
            teleportComponent.mouseLeave().subscribe(() -> editLabel.positioning(editLabel.positioning().get().withX(110)));

            editLabel.mouseEnter().subscribe(() -> editLabel.color(Color.ofArgb(0x00D7FF)));
            editLabel.mouseLeave().subscribe(() -> editLabel.color(Color.ofArgb(0x0096FF)));
            editLabel.cursorStyle(CursorStyle.HAND);

            editLabel.mouseDown().subscribe((mouseX, mouseY, button) -> {
                UISounds.playInteractionSound();

                if (floatingAnchor.children().size() != 0 && floatingAnchor.positioning().get().y == teleportButton.getY()) {
                    this.clearAnchor(floatingAnchor);
                    return true;
                }

                var floating = this.model.expandTemplate(FlowLayout.class, "edit-box", Map.of("text", target));
                var editBox = widget(floating, EditBox.class, "text-field");

                var renameButton = widget(floating, ButtonComponent.class, "rename-button");
                renameButton.onPress(b -> this.menu.renamePoint(target + ":" + editBox.getValue()));
                widget(floating, ButtonComponent.class, "delete-button").onPress(b -> this.menu.deletePoint(target));

                editBox.setResponder(s -> renameButton.active = !s.isBlank() && !targets.contains(s));

                this.clearAnchor(floatingAnchor);
                floatingAnchor.positioning(Positioning.absolute(teleportButton.getX() + teleportButton.getWidth() + 10, teleportButton.getY()));
                floatingAnchor.child(floating);

                return true;
            });

            teleportButton.onPress((ButtonComponent button) -> this.menu.requestTeleport(target));
        }

    }

    private void clearAnchor(FlowLayout layout) {
        if (layout.children().size() < 1) return;
        layout.removeChild(layout.children().get(0));
    }

    public void refresh() {
        this.rebuildWidgets();
    }

    private static <T> T widget(ParentComponent root, Class<T> type, String id) {
        return type.cast(root.childById(Component.class, id));
    }

    @Override
    protected void renderLabels(GuiGraphics context, int mouseX, int mouseY) {}
}
