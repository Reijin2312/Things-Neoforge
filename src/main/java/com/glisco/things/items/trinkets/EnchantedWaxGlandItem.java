package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.Things;
import com.glisco.things.client.SimplePlayerTrinketRenderer;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.blaze3d.vertex.PoseStack;
import top.theillusivec4.curios.api.SlotContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class EnchantedWaxGlandItem extends TrinketItemWithOptionalTooltip {

    public EnchantedWaxGlandItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void tick(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        var entity = reference.entity();

        if (entity.isInWater()) {
            entity.push(0, 0.005, 0);
        } else if (entity.isInLava() && ThingsEquipment.equipped(entity, ThingsItems.HADES_CRYSTAL)) {
            entity.push(0, 0.02, 0);
        }
    }

    public static final class Renderer implements SimplePlayerTrinketRenderer {
        @Override
        @OnlyIn(Dist.CLIENT)
        public void align(ItemStack stack, SlotContext reference, HumanoidModel<?> model, PoseStack matrices) {
            SimplePlayerTrinketRenderer.moveToPart(matrices, model.body, 0,-0.6,-1);
            matrices.scale(.5f, .5f, .5f);
            matrices.translate(0, 0, -.04);
        }
    }
}
