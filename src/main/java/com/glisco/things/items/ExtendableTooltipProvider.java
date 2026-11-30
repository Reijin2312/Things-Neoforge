package com.glisco.things.items;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.*;
import java.util.List;
import java.util.Optional;

public interface ExtendableTooltipProvider {

    Component TOOLTIP_HINT = Component.translatable("text.things.tooltip_hint");

    String tooltipTranslationKey();

    default boolean hasExtendedTooltip() {
        return true;
    }

    default void tryAppend(List<Component> tooltip) {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist().isDedicatedServer() || !this.hasExtendedTooltip()) return;

        if (Minecraft.getInstance().hasShiftDown()) this.append(tooltip);
        else tooltip.add(TOOLTIP_HINT);
    }

    default void append(List<Component> tooltip) {
        this.appendWrapped(tooltip, Component.translatable(this.tooltipTranslationKey()));
    }

    default void appendWrapped(List<Component> tooltip, Component toAppend) {
        Minecraft.getInstance().font.getSplitter().splitLines(toAppend, 220, Style.EMPTY.applyFormat(ChatFormatting.GRAY))
                .stream()
                .map(VisitableTextContent::new)
                .map(MutableComponent::create)
                .forEach(tooltip::add);
    }

    record VisitableTextContent(FormattedText content) implements ComponentContents {


        @Override
        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> visitor, Style style) {
            return this.content.visit(visitor, style);
        }

        @Override
        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> visitor) {
            return this.content.visit(visitor);
        }

        @Override
        public MapCodec<? extends ComponentContents> codec() {
            return MapCodec.unit(this);
        }
    }
}
