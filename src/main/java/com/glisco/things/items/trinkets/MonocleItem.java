package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class MonocleItem extends TrinketItemWithOptionalTooltip {

    public MonocleItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void tick(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        if (!(reference.entity() instanceof ServerPlayer player)) return;

        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 610, 0, true, false, true));
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        if (!(reference.entity() instanceof ServerPlayer player)) return;

        player.removeEffect(MobEffects.NIGHT_VISION);
    }

    public static final class Renderer implements SimplePlayerTrinketRenderer {
        @Override
        @OnlyIn(Dist.CLIENT)
        public void align(ItemStack stack, SlotContext reference, HumanoidModel<?> model, PoseStack matrices) {
            model.head.translateAndRotate(matrices);
            matrices.translate(0, -.25, -.25);
            matrices.scale(.5f, .5f, .5f);
            matrices.mulPose(Axis.XP.rotationDegrees(180));
            matrices.mulPose(Axis.YP.rotationDegrees(180));
            matrices.scale(.5f, .5f, .5f);
            matrices.translate(-.5, -.195, -.05f);//.25, ,-.05f
        }
    }
}
