package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class HadesCrystalItem extends TrinketItemWithOptionalTooltip implements SimplePlayerTrinketRenderer {

    public HadesCrystalItem() {
        super(new Item.Properties().stacksTo(1).fireResistant());
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return;

        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 5, 0, true, false, true));
        if (player.isOnFire()) player.setRemainingFireTicks(0);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void align(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, PoseStack matrices, float headYaw, float headPitch) {
        model.body.translateAndRotate(matrices);
        matrices.mulPose(Axis.XP.rotationDegrees(180));
        matrices.scale(.5f, .5f, .5f);
        matrices.translate(0, .4, -.05);
    }
}
