package com.glisco.things.items.trinkets;

import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import com.glisco.things.compat.curios.ThingsCurio;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AppleTrinket implements ThingsCurio {

    @Override
    public boolean canEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        return Things.CONFIG.appleTrinket() && ThingsCurio.super.canEquip(stack, slot, entity);
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {
        if (!Things.CONFIG.appleTrinket() || !(entity instanceof ServerPlayer player)) return;

        if (player.getFoodData().getFoodLevel() > 16) return;

        if (!ThingsEquipment.equipped(player, Items.APPLE)) return;

        player.getFoodData().eat(Items.APPLE, stack);
        stack.shrink(1);

        player.playNotifySound(SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 1, 1);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Renderer implements SimplePlayerTrinketRenderer {

        @Override
        public void render(ItemStack stack, SlotContext slotReference, EntityModel<? extends LivingEntity> contextModel, PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
            if (!Things.CONFIG.renderAppleTrinket()) return;
            SimplePlayerTrinketRenderer.super.render(stack, slotReference, contextModel, matrices, vertexConsumers, light, entity, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
        }

        @Override
        public void align(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, PoseStack matrices, float headYaw, float headPitch) {
            model.head.translateAndRotate(matrices);
            matrices.translate(0, -.25, -.31);
            matrices.scale(.5f, .5f, .5f);
            matrices.mulPose(Axis.XP.rotationDegrees(180));
        }
    }

}
