package com.glisco.things.mixin;

import io.wispforest.accessories.api.AccessoriesCapability;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void things$readLegacySockData(CompoundTag tag, CallbackInfo ci) {
        var player = (Player) (Object) this;
        if (player.hasData(Things.SOCK_DATA) || !tag.contains("cardinal_components", Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag oldComponents = tag.getCompound("cardinal_components");
        if (oldComponents.contains("things:sock_data", Tag.TAG_COMPOUND)) {
            Things.sockData(player).deserializeNBT(player.registryAccess(), oldComponents.getCompound("things:sock_data"));
        }
    }


    @Inject(method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;", at = @At("TAIL"))
    public void onConsume(Level world, ItemStack stack, FoodProperties foodComponent, CallbackInfoReturnable<ItemStack> cir) {

        if (!stack.getItem().equals(Items.POISONOUS_POTATO)) return;

        var player = (Player) (Object) this;
        var capability = AccessoriesCapability.get(player);

        if (capability == null || !capability.isEquipped(ThingsItems.LUCK_OF_THE_IRISH)) return;

        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 0));
        player.removeEffect(MobEffects.POISON);
    }
}
