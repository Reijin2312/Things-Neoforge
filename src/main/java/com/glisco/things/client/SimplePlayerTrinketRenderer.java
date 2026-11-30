package com.glisco.things.client;

import com.glisco.things.Things;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@FunctionalInterface
public interface SimplePlayerTrinketRenderer extends ICurioRenderer {
    @Override
    default <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
            ItemStack stack, SlotContext slot, PoseStack matrices, SubmitNodeCollector collector,
            int light, S renderState, RenderLayerParent<S, M> parent,
            EntityRendererProvider.Context context, float headYaw, float headPitch) {
        if (!Things.CONFIG.renderTrinkets() || !(parent.getModel() instanceof HumanoidModel<?> model)) return;
        var item = new ItemStackRenderState();
        context.getItemModelResolver().updateForLiving(item, stack, ItemDisplayContext.FIXED, slot.entity());

        matrices.pushPose();
        align(stack, slot, model, matrices);
        item.submit(matrices, collector, light, OverlayTexture.NO_OVERLAY, 0);
        matrices.popPose();
    }

    void align(ItemStack stack, SlotContext slot, HumanoidModel<?> model, PoseStack matrices);

    static void moveToPart(PoseStack matrices, ModelPart part, double x, double y, double z) {
        part.translateAndRotate(matrices);
        matrices.translate(-x / 4, (1 - y) * 0.375, -z / 8);
        matrices.scale(.5f, .5f, .5f);
        matrices.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(180)));
    }
}
