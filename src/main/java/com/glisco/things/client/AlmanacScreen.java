package com.glisco.things.client;

import com.glisco.things.Things;
import com.glisco.things.mixin.client.access.BookViewScreenAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public final class AlmanacScreen extends BookViewScreen {
    private static final Gson GSON = new Gson();
    private static final String DIRECTORY = "patchouli_books/almanac/";
    private static final Pattern MARKUP = Pattern.compile("\\$\\(([^)]*)\\)");

    private final Map<Integer, Illustration> illustrations;

    private AlmanacScreen(BookContent book) {
        super(new BookAccess(book.pages()));
        illustrations = book.illustrations();
    }

    private record BookContent(List<Component> pages, Map<Integer, Illustration> illustrations) {}

    private record Illustration(Identifier texture, int width, int height) {
        private static Illustration load(ResourceManager resources, Identifier texture) {
            try (var stream = resources.open(texture); var image = NativeImage.read(stream)) {
                double scale = Math.min(114.0 / image.getWidth(), 112.0 / image.getHeight());
                return new Illustration(texture, Math.max(1, (int) (image.getWidth() * scale)),
                        Math.max(1, (int) (image.getHeight() * scale)));
            } catch (IOException exception) {
                throw new java.io.UncheckedIOException("Could not read Almanac illustration " + texture, exception);
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        var book = (BookViewScreenAccessor) (BookViewScreen) this;
        var image = illustrations.get(book.things$currentPage());
        if (image == null) return;
        int x = book.things$backgroundLeft() + 36 + (114 - image.width()) / 2;
        int y = book.things$backgroundTop() + 32 + (112 - image.height()) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, image.texture(), x, y, 0, 0,
                image.width(), image.height(), image.width(), image.height());
    }

    public static void open() {
        var client = Minecraft.getInstance();
        client.gui.setScreen(new AlmanacScreen(loadBook(client)));
    }

    private static BookContent loadBook(Minecraft client) {
        var resources = client.getResourceManager();
        var entries = new LinkedHashMap<String, JsonObject>();
        loadEntries(resources, "en_us", entries);
        var locale = client.getLanguageManager().getSelected();
        if (!locale.equals("en_us")) loadEntries(resources, locale, entries);
        var recipes = resources.getResource(Things.id("almanac/recipes.json")).map(AlmanacScreen::read).orElse(new JsonObject());
        var pages = new ArrayList<Component>();
        var illustrations = new LinkedHashMap<Integer, Illustration>();
        var tableOfContents = new ArrayList<Component>();

        var order = entries.entrySet().stream().sorted(Comparator
                .comparing((Map.Entry<String, JsonObject> entry) -> !entry.getKey().equals("landing_page"))
                .thenComparing(entry -> entry.getValue().get("category").getAsString())
                .thenComparing(entry -> entry.getValue().get("name").getAsString())).toList();

        var entryNumbers = new LinkedHashMap<String, Integer>();
        for (int i = 0; i < order.size(); i++) entryNumbers.put(order.get(i).getKey(), i);
        var firstPages = new ArrayList<Integer>();
        var indexPages = (order.size() + 7) / 8;
        for (var entry : order) {
            var title = entry.getValue().get("name").getAsString();
            int page = indexPages + pages.size() + 1;
            firstPages.add(page);
            tableOfContents.add(Component.literal(title).withStyle(style -> style
                    .withColor(ChatFormatting.DARK_BLUE).withClickEvent(new ClickEvent.ChangePage(page))));
            for (var chapterPage : entry.getValue().getAsJsonArray("pages")) {
                var data = chapterPage.getAsJsonObject();
                if (data.has("images")) {
                    for (var image : data.getAsJsonArray("images")) {
                        var texture = Identifier.parse(image.getAsString());
                        illustrations.put(indexPages + pages.size(), Illustration.load(resources, texture));
                        pages.add(Component.empty());
                    }
                    continue;
                }
                MutableComponent content = Component.literal(title).withStyle(ChatFormatting.BOLD)
                        .append(Component.literal("\n\n").withStyle(style -> style.withBold(false)));
                Component body;
                if (data.has("text")) {
                    body = format(data.get("text").getAsString(), entryNumbers);
                } else {
                    String id = data.get("recipe").getAsString();
                    body = renderRecipe(recipes.getAsJsonObject(id), id);
                }
                content.append(body.copy().withStyle(style -> style.withBold(false)));
                var lines = client.font.getSplitter().splitLines(content, 114, Style.EMPTY);
                for (int start = 0; start < lines.size(); start += 12) {
                    var sheet = Component.empty();
                    for (var line : lines.subList(start, Math.min(start + 12, lines.size()))) {
                        line.visit((style, text) -> {
                            sheet.append(Component.literal(text).setStyle(style));
                            return java.util.Optional.empty();
                        }, Style.EMPTY);
                        sheet.append("\n");
                    }
                    pages.add(sheet);
                }
            }
        }

        for (int i = 0; i < pages.size(); i++) {
            if (illustrations.containsKey(indexPages + i)) continue;
            var resolved = Component.empty();
            pages.get(i).visit((style, text) -> {
                if (style.getClickEvent() instanceof ClickEvent.ChangePage link) {
                    style = style.withClickEvent(new ClickEvent.ChangePage(firstPages.get(link.page() - 1)));
                }
                resolved.append(Component.literal(text).setStyle(style));
                return java.util.Optional.empty();
            }, Style.EMPTY);
            pages.set(i, resolved);
        }

        for (int start = 0; start < tableOfContents.size(); start += 8) {
            var index = Component.translatable("item.things.things_almanac").append("\n\n");
            tableOfContents.subList(start, Math.min(start + 8, tableOfContents.size()))
                    .forEach(title -> index.append(title).append("\n"));
            pages.add(start / 8, index);
        }
        if (pages.isEmpty()) pages.add(Component.translatable("item.things.things_almanac"));
        return new BookContent(List.copyOf(pages), Map.copyOf(illustrations));
    }

    private static void loadEntries(ResourceManager resources, String language, Map<String, JsonObject> entries) {
        String prefix = DIRECTORY + language + "/entries/";
        resources.listResources(prefix.substring(0, prefix.length() - 1),
                id -> id.getNamespace().equals(Things.MOD_ID) && id.getPath().endsWith(".json"))
                .forEach((id, resource) -> {
                    var page = read(resource);
                    if (page.has("pages") && page.has("name") && page.has("category")) {
                        String path = id.getPath();
                        entries.put(entryId(path.substring(prefix.length(), path.length() - 5)), page);
                    }
                });
    }

    private static String entryId(String path) {
        return switch (path) {
            case "items/gleaming_materials" -> "gleaming_materials";
            case "blocks/diamond_pressure_plate", "blocks/gleaming_ore", "blocks/glowstone_fixtures" ->
                    path.substring("blocks/".length());
            default -> path;
        };
    }

    private static JsonObject read(Resource resource) {
        try (var reader = resource.openAsReader()) {
            return GSON.fromJson(reader, JsonObject.class);
        } catch (IOException | com.google.gson.JsonParseException exception) {
            LogUtils.getLogger().warn("Could not read a Things Almanac resource", exception);
            return new JsonObject();
        }
    }

    private static Component format(String text, Map<String, Integer> entryNumbers) {
        var result = Component.empty();
        var style = Style.EMPTY;
        var matcher = MARKUP.matcher(text);
        int offset = 0;
        while (matcher.find()) {
            result.append(Component.literal(text.substring(offset, matcher.start())).setStyle(style));
            offset = matcher.end();
            String token = matcher.group(1);
            if (token.equals("br") || token.equals("br2")) {
                result.append(token.equals("br") ? "\n" : "\n\n");
                continue;
            }
            if (token.startsWith("k:")) {
                result.append(Component.keybind(token.substring(2)).setStyle(style));
                continue;
            }
            if (token.startsWith("l:http")) {
                var target = URI.create(token.substring(2));
                style = Style.EMPTY.withColor(ChatFormatting.DARK_BLUE).withClickEvent(new ClickEvent.OpenUrl(target));
            } else if (token.startsWith("l:things:")) {
                var target = entryNumbers.get(entryId(token.substring("l:things:".length())));
                style = target == null ? Style.EMPTY : Style.EMPTY.withColor(ChatFormatting.DARK_BLUE)
                        .withClickEvent(new ClickEvent.ChangePage(target + 1));
            } else if (token.length() == 1 && ChatFormatting.getByCode(token.charAt(0)) != null) {
                style = Style.EMPTY.applyFormat(ChatFormatting.getByCode(token.charAt(0)));
            } else {
                style = Style.EMPTY;
            }
        }
        return result.append(Component.literal(text.substring(offset)).setStyle(style));
    }

    private static Component renderRecipe(JsonObject recipe, String id) {
        if (recipe == null) return name(id);
        var display = Component.empty();
        if (recipe.has("pattern")) {
            for (var row : recipe.getAsJsonArray("pattern")) {
                display.append(row.getAsString().replace(" ", "·")).append("\n");
            }
            display.append("\n");
            recipe.getAsJsonObject("key").entrySet().forEach(entry -> display
                    .append(entry.getKey()).append("  ").append(ingredient(entry.getValue())).append("\n"));
        } else if (recipe.has("ingredients")) {
            for (var entry : recipe.getAsJsonArray("ingredients")) {
                display.append("• ").append(ingredient(entry)).append("\n");
            }
        }
        if (recipe.has("result")) {
            var output = recipe.getAsJsonObject("result");
            var count = output.has("count") ? output.get("count").getAsInt() : 1;
            display.append("\n→ ").append(name(output.get("id").getAsString()));
            if (count > 1) display.append(" ×" + count);
        }
        return display;
    }

    private static Component ingredient(JsonElement ingredient) {
        if (!ingredient.isJsonArray()) return name(ingredient.getAsString());
        var names = Component.empty();
        for (var option : ingredient.getAsJsonArray()) {
            if (!names.getSiblings().isEmpty()) names.append(" / ");
            names.append(name(option.getAsString()));
        }
        return names;
    }

    private static Component name(String id) {
        if (id.startsWith("#")) return Component.literal(id);
        var identifier = Identifier.tryParse(id);
        return identifier == null ? Component.literal(id) : BuiltInRegistries.ITEM.getOptional(identifier)
                .map(item -> item.getDefaultInstance().getHoverName()).orElse(Component.literal(id));
    }
}
