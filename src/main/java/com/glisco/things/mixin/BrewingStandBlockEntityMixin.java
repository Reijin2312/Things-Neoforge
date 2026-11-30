package com.glisco.things.mixin;

import com.glisco.things.items.ThingsItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public class BrewingStandBlockEntityMixin {

    @Inject(method = "isBrewable", at = @At("HEAD"), cancellable = true)
    private static void checkCraft(NonNullList<ItemStack> slots, CallbackInfoReturnable<Boolean> cir) {
        if (!slots.get(3).is(Items.ENDER_PEARL)) return;

        for (int i = 0; i < 3; i++) {
            if (!(slots.get(i).getItem() instanceof PotionItem)) continue;
            if (!PotionUtils.getPotion(slots.get(i)).equals(Potions.AWKWARD)) continue;

            cir.setReturnValue(true);
            return;
        }
    }

    @Inject(method = "doBrew", at = @At("HEAD"), cancellable = true)
    private static void doCraft(Level world, BlockPos pos, NonNullList<ItemStack> slots, CallbackInfo ci) {
        var addition = slots.get(3);

        if (!addition.is(Items.ENDER_PEARL)) return;
        addition.shrink(1);

        for (int i = 0; i < 3; i++) {
            if (!(slots.get(i).getItem() instanceof PotionItem)) continue;
            if (!PotionUtils.getPotion(slots.get(i)).equals(Potions.AWKWARD)) continue;

            slots.set(i, new ItemStack(ThingsItems.RECALL_POTION));
        }

        world.levelEvent(LevelEvent.SOUND_BREWING_STAND_BREW, pos, 0);
        ci.cancel();
    }

}
