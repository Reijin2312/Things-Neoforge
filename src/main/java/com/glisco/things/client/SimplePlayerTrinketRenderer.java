package com.glisco.things.client;

import com.glisco.things.Things;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@FunctionalInterface
public interface SimplePlayerTrinketRenderer extends ICurioRenderer {

    @Override
    default <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slot, PoseStack matrices, RenderLayerParent<T, M> parent,
            MultiBufferSource buffers, int light, float limbAngle, float limbDistance, float tickDelta,
            float animationProgress, float headYaw, float headPitch) {
        render(stack, slot, parent.getModel(), matrices, buffers, light, slot.entity(),
                limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
    }

    @OnlyIn(Dist.CLIENT)
    @SuppressWarnings("unchecked")
    default void render(ItemStack stack, SlotContext slotReference, EntityModel<? extends LivingEntity> contextModel, PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (!Things.CONFIG.renderTrinkets()) return;
        if (!(entity instanceof AbstractClientPlayer player) || !(contextModel instanceof PlayerModel<?>)) return;

        matrices.pushPose();
        align(player, (PlayerModel<AbstractClientPlayer>) contextModel, matrices, headYaw, headPitch);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, entity.level(), 0);
        matrices.popPose();
    }

    @OnlyIn(Dist.CLIENT)
    static void moveToPart(PoseStack matrices, ModelPart part, double x, double y, double z) {
        part.translateAndRotate(matrices);
        matrices.translate(-x / 4, (1 - y) * 0.375, -z / 8);
        matrices.scale(.5f, .5f, .5f);
        matrices.mulPose(Axis.XP.rotationDegrees(180));
    }

    @OnlyIn(Dist.CLIENT)
    void align(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, PoseStack matrices, float headYaw, float headPitch);
}
