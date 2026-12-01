package com.glisco.things.items.trinkets;

import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.compat.curios.ThingsCurio;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

public class AppleTrinket implements ThingsCurio {
    @Override
    public boolean canEquip(ItemStack stack, SlotContext slot, LivingEntity wearer) {
        return Things.CONFIG.appleTrinket();
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity wearer) {
        if (!Things.CONFIG.appleTrinket() || !(wearer instanceof ServerPlayer player)) return;
        if (player.getFoodData().getFoodLevel() > 16) return;
        var food = stack.get(DataComponents.FOOD);
        if (food == null) return;

        player.getFoodData().eat(food);
        stack.shrink(1);
        player.playSound(SoundEvents.PLAYER_BURP, 1, 1);
    }

    public static class Renderer implements SimplePlayerTrinketRenderer {
        @Override
        public <S extends net.minecraft.client.renderer.entity.state.LivingEntityRenderState,
                M extends net.minecraft.client.model.EntityModel<? super S>> void render(
                ItemStack stack, SlotContext slot, PoseStack matrices, net.minecraft.client.renderer.SubmitNodeCollector collector, int light,
                S state, net.minecraft.client.renderer.entity.RenderLayerParent<S, M> parent,
                net.minecraft.client.renderer.entity.EntityRendererProvider.Context context, float yaw, float pitch) {
            if (!Things.CONFIG.renderAppleTrinket()) return;
            for (int count = 0; count < stack.getCount(); count++) {
                matrices.pushPose();
                matrices.translate(0, 0, count / 16f);
                SimplePlayerTrinketRenderer.super.render(stack, slot, matrices, collector, light, state, parent, context, yaw, pitch);
                matrices.popPose();
            }
        }

        @Override
        public void align(ItemStack stack, SlotContext slot, HumanoidModel<?> model, PoseStack matrices) {
            model.head.translateAndRotate(matrices);
            matrices.translate(0, -.25, -.31);
            matrices.scale(.5f, .5f, .5f);
            matrices.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(180)));
        }
    }
}
