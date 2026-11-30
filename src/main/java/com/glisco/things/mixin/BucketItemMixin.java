package com.glisco.things.mixin;

import com.glisco.things.items.ThingsItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BucketItem.class)
public class BucketItemMixin {

    @Inject(method = "getEmptySuccessItem", at = @At("HEAD"), cancellable = true)
    private static void preserverBaterWucket(ItemStack stack, Player player, CallbackInfoReturnable<ItemStack> cir) {
        if (!stack.is(ThingsItems.BATER_WUCKET)) return;
        cir.setReturnValue(stack);
    }

}
