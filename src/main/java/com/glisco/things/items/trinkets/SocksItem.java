package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.Things;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import top.theillusivec4.curios.api.SlotContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SocksItem extends TrinketItemWithOptionalTooltip {

    public static final String JUMPY_KEY = "Jumpy";
    public static final String JUMP_BOOST_TOGGLE_KEY = "JumpBoostDisabled";
    public static final String SPEED_KEY = "Speed";

    public SocksItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static ItemStack create(int speed, boolean jumpy) {
        var stack = new ItemStack(ThingsItems.SOCKS);
        LegacyItemData.put(stack, SocksItem.SPEED_KEY, speed);
        LegacyItemData.put(stack, SocksItem.JUMPY_KEY, jumpy);
        return stack;
    }

    @Override
    public void tick(ItemStack stack, SlotContext slotRef, LivingEntity entity) {
        if (!(entity instanceof Player player)) return;

        final var sockData = Things.sockData(player);
        final var nbt = stack.getOrCreateTag();

        sockData.jumpySocksEquipped = LegacyItemData.getBoolean(nbt, JUMPY_KEY);
        if (player.level().isClientSide) return;

        sockData.updateSockSpeed(slotRef.index(), LegacyItemData.getInt(nbt, SPEED_KEY) + 1);

        if (!sockData.jumpySocksEquipped || LegacyItemData.getBoolean(nbt, JUMP_BOOST_TOGGLE_KEY)) return;
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 5, 1, true, false, true));
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        if (entity instanceof Player wearer) Things.sockData(wearer).jumpySocksEquipped = false;

        if (!(entity instanceof ServerPlayer player)) return;
        int speed = LegacyItemData.getInt(stack, SPEED_KEY, 0);

        Things.sockData(player).modifySpeed(-Things.CONFIG.sockPerLevelSpeedAmplifier() * (speed + 1));
        Things.sockData(player).clearSockSpeed(slot.index());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void append(List<Component> tooltip) {
        this.appendWrapped(tooltip, Component.translatable(this.tooltipTranslationKey(), ThingsClient.TOGGLE_SOCKS_JUMP_BOOST.getTranslatedKeyMessage()));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        if (LegacyItemData.getBoolean(stack, JUMPY_KEY, false)) {
            tooltip.add(Component.literal("↑ ").withStyle(style -> style.withColor(LegacyItemData.getBoolean(stack, JUMP_BOOST_TOGGLE_KEY, false) ? 0xAAAAAA : 0x34d49c))
                    .append(Component.translatable("item.things.socks.jumpy").withStyle(ChatFormatting.GRAY)));
        }

        int speed = LegacyItemData.getInt(stack, SocksItem.SPEED_KEY, 0);
        if (speed < 3) {
            tooltip.add(Component.literal("☄ ").withStyle(style -> style.withColor(0x34b1d4))
                    .append(Component.translatable("item.things.socks.speed_" + speed).withStyle(ChatFormatting.GRAY)));
        } else {
            tooltip.add(Component.literal("☄ ").withStyle(style -> style.withColor(0x34b1d4))
                    .append(Component.translatable("item.things.socks.speed_illegal").withStyle(ChatFormatting.RED))
                    .append(Component.literal(" (" + speed + ")").withStyle(ChatFormatting.RED)));
        }

        tooltip.add(Component.literal(" "));

        super.appendHoverText(stack, world, tooltip, context);
    }
}
