package com.glisco.things.mixin;

import com.glisco.things.misc.SockDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(Player.class)
public class PlayerEntityMixin implements SockDataComponent.Holder {

    @Unique private SockDataComponent things$socks;

    @Override
    public SockDataComponent things$sockData() {
        if (things$socks == null) things$socks = new SockDataComponent((Player) (Object) this);
        return things$socks;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void things$saveSocks(CompoundTag save, CallbackInfo ci) {
        if (things$socks == null) return;
        var data = new CompoundTag();
        things$socks.writeToNbt(data);
        save.put("things:sock_data", data);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void things$loadSocks(CompoundTag save, CallbackInfo ci) {
        if (save.contains("things:sock_data", Tag.TAG_COMPOUND)) {
            things$sockData().readFromNbt(save.getCompound("things:sock_data"));
        } else {
            var original = save.getCompound("cardinal_components");
            if (original.contains("things:sock_data", Tag.TAG_COMPOUND)) {
                things$sockData().readFromNbt(original.getCompound("things:sock_data"));
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void things$tickSocks(CallbackInfo ci) {
        if (things$socks != null && !((Player) (Object) this).level().isClientSide) {
            things$socks.serverTick();
        }
    }
}
