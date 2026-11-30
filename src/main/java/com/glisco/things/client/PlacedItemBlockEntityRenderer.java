package com.glisco.things.client;

import com.glisco.things.blocks.PlacedItemBlockEntity;
import com.glisco.things.blocks.ThingsBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PlacedItemBlockEntityRenderer implements BlockEntityRenderer<PlacedItemBlockEntity, PlacedItemBlockEntityRenderer.State> {
    private final ItemModelResolver itemModels;

    public PlacedItemBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        itemModels = context.itemModelResolver();
    }

    public static final class State extends BlockEntityRenderState {
        private final ItemStackRenderState item = new ItemStackRenderState();
        private float scale;
        private int rotation;
        private net.minecraft.core.Direction facing;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PlacedItemBlockEntity entity, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay overlay) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTick, camera, overlay);
        var item = entity.getItem();
        state.scale = item.getItem() instanceof BlockItem ? 0.5f : 0.4f;
        state.rotation = entity.getRotation();
        var block = entity.getBlockState();
        state.facing = block.is(ThingsBlocks.PLACED_ITEM) ? block.getValue(BlockStateProperties.FACING) : null;
        itemModels.updateForTopItem(state.item, item, ItemDisplayContext.FIXED, entity.getLevel(), null, 0);
    }

    @Override
    public void submit(State state, PoseStack matrixStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.facing == null || state.item.isEmpty()) return;
        matrixStack.pushPose();
        switch (state.facing) {
            case UP -> {
                matrixStack.translate(0.5, 0.97, 0.5);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(180)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.YN.rotationDegrees(state.rotation * 45)));
            }
            case DOWN -> {
                matrixStack.translate(0.5, 0.03, 0.5);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.YN.rotationDegrees(state.rotation * 45)));
            }
            case EAST -> {
                matrixStack.translate(0.97, 0.5, 0.5);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XN.rotationDegrees(90 - state.rotation * 45)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(90)));
            }
            case WEST -> {
                matrixStack.translate(0.03, 0.5, 0.5);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XN.rotationDegrees(90 + state.rotation * 45)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZN.rotationDegrees(90)));
            }
            case NORTH -> {
                matrixStack.translate(0.5, 0.5, 0.03);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XN.rotationDegrees(90)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.ZP.rotationDegrees(180)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(-state.rotation * 45)));
            }
            case SOUTH -> {
                matrixStack.translate(0.5, 0.5, 0.97);
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XN.rotationDegrees(90)));
                matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(-state.rotation * 45)));
            }
        }
        matrixStack.scale(state.scale, state.scale, state.scale);
        matrixStack.mulPose(new org.joml.Matrix4f().rotation(Axis.XP.rotationDegrees(90f)));
        state.item.submit(matrixStack, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        matrixStack.popPose();
    }
}
