package com.glisco.things.items.trinkets;

import com.glisco.things.compat.curios.ThingsEquipment;
import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class EnchantedWaxGlandItem extends TrinketItemWithOptionalTooltip implements SimplePlayerTrinketRenderer {

    public EnchantedWaxGlandItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {
        if (!(entity instanceof Player player)) return;

        if (player.isInWater()) {
            player.push(0, 0.005, 0);
        } else if (player.isInLava() && ThingsEquipment.equipped(player, ThingsItems.HADES_CRYSTAL)) {
            player.push(0, 0.02, 0);
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void align(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, PoseStack matrices, float headYaw, float headPitch) {
        model.body.translateAndRotate(matrices);
        matrices.mulPose(Axis.XP.rotationDegrees(180));
        matrices.mulPose(Axis.YP.rotationDegrees(180));
        matrices.scale(.5f, .5f, .5f);
        matrices.translate(0, -.6, .585);
    }
}
