package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public class EnderPouchItem extends TrinketItemWithOptionalTooltip {

    public EnderPouchItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void append(List<Component> tooltip) {
        tooltip.add(Component.translatable(this.tooltipTranslationKey(), ThingsClient.OPEN_ENDER_CHEST.getTranslatedKeyMessage()));
    }

    public static final class Renderer implements SimplePlayerTrinketRenderer {
        @Override
        @OnlyIn(Dist.CLIENT)
        public void align(ItemStack stack, SlotContext reference, HumanoidModel<?> model, PoseStack matrices) {
            SimplePlayerTrinketRenderer.moveToPart(matrices, model.body, 1, -0.925, 0);
            matrices.mulPose(Axis.YP.rotationDegrees(-90));
            matrices.scale(.35f, .35f, .35f);
            matrices.translate(0, 0, 0.015);
        }
    }
}
