package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import java.util.List;

public class EnderPouchItem extends TrinketItemWithOptionalTooltip implements SimplePlayerTrinketRenderer {

    public EnderPouchItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void append(List<Component> tooltip) {
        tooltip.add(Component.translatable(this.tooltipTranslationKey(), ThingsClient.OPEN_ENDER_CHEST.getTranslatedKeyMessage()));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void align(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, PoseStack matrices, float headYaw, float headPitch) {
        model.body.translateAndRotate(matrices);
        matrices.mulPose(Axis.XP.rotationDegrees(180));
        matrices.mulPose(Axis.YP.rotationDegrees(-90));
        matrices.scale(.35f, .35f, .35f);
        matrices.translate(-.45, -.8, .725);
    }
}
