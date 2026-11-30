package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class LuckOfTheIrishItem extends TrinketItemWithOptionalTooltip {

    public LuckOfTheIrishItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    public static final class Renderer implements SimplePlayerTrinketRenderer {
        @Override
        public void align(ItemStack stack, SlotContext reference, HumanoidModel<?> model, PoseStack matrices) {
            SimplePlayerTrinketRenderer.moveToPart(matrices, model.body, -0.55, .65, 1);
            matrices.mulPose(new org.joml.Matrix4f().rotation(Axis.YP.rotationDegrees(180)));
            matrices.scale(.25f, .25f, .25f);
            matrices.translate(0, 0, -.055);
        }
    }
}
