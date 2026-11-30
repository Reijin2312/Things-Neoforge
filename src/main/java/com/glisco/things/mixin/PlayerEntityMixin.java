package com.glisco.things.mixin;

import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.misc.SockDataComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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

    @Inject(method = "eat", at = @At("TAIL"))
    public void onConsume(Level world, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {

        if (!stack.getItem().equals(Items.POISONOUS_POTATO)) return;

        Player player = (Player) (Object) this;
        if (!ThingsEquipment.equipped(player, ThingsItems.LUCK_OF_THE_IRISH)) return;

        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.LUCK, 400, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 2, 0));
        player.removeEffect(MobEffects.POISON);
    }
}
