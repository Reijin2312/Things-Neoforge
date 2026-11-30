package com.glisco.things.mixin;

import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import net.minecraft.world.level.storage.ValueInput;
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
    private void things$readLegacySockData(ValueInput input, CallbackInfo ci) {
        var player = (Player) (Object) this;
        if (!player.hasData(Things.SOCK_DATA)) {
            input.child("cardinal_components").flatMap(components -> components.child("things:sock_data"))
                    .ifPresent(Things.sockData(player)::deserialize);
        }
    }


}
