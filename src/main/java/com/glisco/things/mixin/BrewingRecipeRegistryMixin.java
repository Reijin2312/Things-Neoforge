package com.glisco.things.mixin;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PotionBrewing.class)
public class BrewingRecipeRegistryMixin {

    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private static void allowEnderPearl(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(Items.ENDER_PEARL)) cir.setReturnValue(true);
    }

}
