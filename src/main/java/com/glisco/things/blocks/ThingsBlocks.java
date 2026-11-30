package com.glisco.things.blocks;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ThingsBlocks {
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    public static final Block STONE_GLOWSTONE_FIXTURE = register("stone_glowstone_fixture", new GlowstoneFixtureBlock());
    public static final Block QUARTZ_GLOWSTONE_FIXTURE = register("quartz_glowstone_fixture", new GlowstoneFixtureBlock());
    public static final Block DEEPSLATE_GLOWSTONE_FIXTURE = register("deepslate_glowstone_fixture", new GlowstoneFixtureBlock());

    public static final Block GLEAMING_ORE = register("gleaming_ore", new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DIAMOND_ORE).lightLevel(state -> 5).requiresCorrectToolForDrops(), UniformInt.of(3, 7)));
    public static final Block DEEPSLATE_GLEAMING_ORE = register("deepslate_gleaming_ore", new DropExperienceBlock(BlockBehaviour.Properties.copy(Blocks.DEEPSLATE_DIAMOND_ORE).lightLevel(state -> 5).requiresCorrectToolForDrops(), UniformInt.of(3, 7)));

    public static final Block DIAMOND_PRESSURE_PLATE = register("diamond_pressure_plate", new DiamondPressurePlateBlock());
    public static final BlockItem DIAMOND_PRESSURE_PLATE_ITEM = new BlockItem(ThingsBlocks.DIAMOND_PRESSURE_PLATE, new Item.Properties()) {
        @Override
        public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
            tooltip.add(Component.literal("Players only").withStyle(ChatFormatting.GRAY));
        }
    };

    public static final Block PLACED_ITEM = register("placed_item", new PlacedItemBlock());
    public static final BlockEntityType<PlacedItemBlockEntity> PLACED_ITEM_BLOCK_ENTITY = BlockEntityType.Builder.of(PlacedItemBlockEntity::new, PLACED_ITEM).build(null);

    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    static {
        BLOCKS.forEach((name, block) -> {
            if (block != PLACED_ITEM) ITEMS.put(name, block == DIAMOND_PRESSURE_PLATE
                    ? DIAMOND_PRESSURE_PLATE_ITEM : new BlockItem(block, new Item.Properties()));
        });
    }

    private static Block register(String name, Block block) {
        BLOCKS.put(name, block);
        return block;
    }
}
