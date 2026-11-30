package com.glisco.things.mixin;

import com.glisco.things.Things;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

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
}
