package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.trinkets.AgglomerationItem;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.ArrayList;
import java.util.function.Predicate;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;

public class AgglomerateRecipe extends CustomRecipe {
    public AgglomerateRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer inventory, Level world) {
        int totalItems = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).isEmpty()) continue;
            totalItems++;
        }
        if (totalItems != 3) return false;

        if (!matchOnce(inventory, stack -> stack.is(ThingsItems.EMPTY_AGGLOMERATION))) return false;

        ItemStack firstStack = matchOne(inventory, AgglomerateRecipe::isValidItem);
        if (firstStack == null) return false;

        var firstValidSlots = CuriosApi.getItemStackSlots(firstStack, world).keySet();
        return matchOnce(inventory, stack -> !ItemStack.isSameItem(stack, firstStack) && isValidItem(stack)
                && CuriosApi.getItemStackSlots(stack, world).keySet().stream().anyMatch(firstValidSlots::contains));
    }

    private static boolean isValidItem(ItemStack stack) {
        return !stack.isEmpty() && !stack.is(ThingsItems.EMPTY_AGGLOMERATION) && !stack.is(ThingsItems.AGGLOMERATION)
                && !stack.is(Things.AGGLOMERATION_BLACKLIST);
    }

    @Override
    public ItemStack assemble(CraftingContainer inventory, RegistryAccess drm) {
        ItemStack firstTrinket = matchOne(inventory, stack -> !stack.isEmpty() && !stack.is(ThingsItems.EMPTY_AGGLOMERATION));
        ItemStack secondTrinket = matchOne(inventory, stack -> !stack.isEmpty() && stack != firstTrinket && !stack.is(ThingsItems.EMPTY_AGGLOMERATION));

        return AgglomerationItem.createStack(firstTrinket, secondTrinket);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Serializer.INSTANCE;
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

    private static ItemStack matchOne(CraftingContainer inventory, Predicate<ItemStack> condition) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);

            if (!condition.test(stack)) continue;

            return stack;
        }

        return null;
    }

    public static class Serializer extends SimpleCraftingRecipeSerializer<AgglomerateRecipe> {
        public static final Serializer INSTANCE = new Serializer();

        private Serializer() {
            super(AgglomerateRecipe::new);
        }
    }
}
