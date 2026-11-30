package com.glisco.things.compat.curios;

import com.glisco.things.items.trinkets.AgglomerationItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.Optional;

public final class ThingsEquipment {
    private ThingsEquipment() {}

    public static boolean equipped(LivingEntity wearer, Item item) {
        return find(wearer, item).isPresent();
    }

    public static Optional<ItemStack> find(LivingEntity wearer, Item item) {
        return CuriosApi.getCuriosInventory(wearer).resolve().flatMap(inventory -> {
            var direct = inventory.findFirstCurio(item);
            if (direct.isPresent()) return direct.map(result -> result.stack());
            return inventory.findCurios(stack -> stack.getItem() instanceof AgglomerationItem).stream()
                    .flatMap(result -> AgglomerationItem.contents(result.stack()).stream())
                    .filter(stack -> stack.is(item))
                    .findFirst();
        });
    }
}
