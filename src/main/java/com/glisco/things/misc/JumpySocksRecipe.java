package com.glisco.things.misc;

import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.trinkets.SocksItem;
import java.util.function.Predicate;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class JumpySocksRecipe extends CustomRecipe {

    public JumpySocksRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level world) {
        if (!matchOnce(inventory, stack -> stack.is(ThingsItems.GLEAMING_COMPOUND))) return false;
        if (!matchOnce(inventory, stack -> stack.is(ThingsItems.RABBIT_FOOT_CHARM))) return false;

        return matchOnce(inventory, stack -> stack.is(ThingsItems.SOCKS) && !LegacyItemData.getBoolean(stack, SocksItem.JUMPY_KEY, false));
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess drm) {
        ItemStack socc = null;

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            final var stack = inventory.getItem(i);
            if (!stack.is(ThingsItems.SOCKS)) continue;

            socc = stack.copy();
            break;
        }

        if (socc == null) return ItemStack.EMPTY;

        final var soccNbt = socc.getOrCreateTag();
        LegacyItemData.put(soccNbt, SocksItem.JUMPY_KEY, true);

        return socc;
    }

    private static boolean matchOnce(CraftingContainer inventory, Predicate<ItemStack> condition) {
        boolean found = false;

        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (!condition.test(inventory.getItem(i))) continue;
            if (found) return false;

            found = true;
        }

        return found;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width > 1 && height > 1;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
    }

    public static class Type implements RecipeType<JumpySocksRecipe> {
        public static final Type INSTANCE = new Type();
    }

    public static class Serializer extends SimpleCraftingRecipeSerializer<JumpySocksRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        private Serializer() {
            super(JumpySocksRecipe::new);
        }
    }
}
