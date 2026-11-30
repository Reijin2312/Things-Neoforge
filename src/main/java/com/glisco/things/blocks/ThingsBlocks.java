package com.glisco.things.blocks;

import com.glisco.things.Things;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ThingsBlocks {

    public static final Block STONE_GLOWSTONE_FIXTURE = new GlowstoneFixtureBlock(properties("stone_glowstone_fixture"));
    public static final Block QUARTZ_GLOWSTONE_FIXTURE = new GlowstoneFixtureBlock(properties("quartz_glowstone_fixture"));
    public static final Block DEEPSLATE_GLOWSTONE_FIXTURE = new GlowstoneFixtureBlock(properties("deepslate_glowstone_fixture"));

    public static final Block GLEAMING_ORE = new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE).lightLevel($ -> 5).requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, Things.id("gleaming_ore"))));
    public static final Block DEEPSLATE_GLEAMING_ORE = new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).lightLevel($ -> 5).requiresCorrectToolForDrops().setId(ResourceKey.create(Registries.BLOCK, Things.id("deepslate_gleaming_ore"))));

    public static final Block DIAMOND_PRESSURE_PLATE = new DiamondPressurePlateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE)
            .setId(ResourceKey.create(Registries.BLOCK, Things.id("diamond_pressure_plate"))));
    public static final BlockItem DIAMOND_PRESSURE_PLATE_ITEM = new BlockItem(ThingsBlocks.DIAMOND_PRESSURE_PLATE, itemProperties("diamond_pressure_plate")) {
        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
            super.appendHoverText(stack, context, display, tooltip, type);
            tooltip.accept(Component.literal("Players only").withStyle(ChatFormatting.GRAY));
        }
    };

    public static final Block PLACED_ITEM = new PlacedItemBlock(properties("placed_item"));
    public static final BlockEntityType<PlacedItemBlockEntity> PLACED_ITEM_BLOCK_ENTITY = new BlockEntityType<>(PlacedItemBlockEntity::new, PLACED_ITEM);

    private static BlockBehaviour.Properties properties(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Things.id(name)));
    }

    private static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Things.id(name))).useBlockDescriptionPrefix();
    }

    public static java.util.Map<String, Block> entries() {
        var blocks = new java.util.LinkedHashMap<String, Block>();
        blocks.put("stone_glowstone_fixture", STONE_GLOWSTONE_FIXTURE);
        blocks.put("quartz_glowstone_fixture", QUARTZ_GLOWSTONE_FIXTURE);
        blocks.put("deepslate_glowstone_fixture", DEEPSLATE_GLOWSTONE_FIXTURE);
        blocks.put("gleaming_ore", GLEAMING_ORE);
        blocks.put("deepslate_gleaming_ore", DEEPSLATE_GLEAMING_ORE);
        blocks.put("diamond_pressure_plate", DIAMOND_PRESSURE_PLATE);
        blocks.put("placed_item", PLACED_ITEM);
        return blocks;
    }

    private static final java.util.Map<String, BlockItem> BLOCK_ITEMS = createBlockItems();

    private static java.util.Map<String, BlockItem> createBlockItems() {
        var items = new java.util.LinkedHashMap<String, BlockItem>();
        entries().forEach((name, block) -> {
            if (block != PLACED_ITEM) {
                items.put(name, block == DIAMOND_PRESSURE_PLATE ? DIAMOND_PRESSURE_PLATE_ITEM : new BlockItem(block, itemProperties(name)));
            }
        });
        return items;
    }

    public static java.util.Map<String, BlockItem> blockItems() {
        return BLOCK_ITEMS;
    }
}
