package com.glisco.things.items.trinkets;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.TrinketItemWithOptionalTooltip;
import com.mojang.serialization.Codec;
import top.theillusivec4.curios.api.SlotContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.ArrayList;
import java.util.List;

public class SocksItem extends TrinketItemWithOptionalTooltip {

    public static final DataComponentType<Integer> SPEED = DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build();

    public static final DataComponentType<Boolean> JUMPY_AND_ENABLED = DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build();

    public SocksItem(Item.Properties properties) {
        super(properties.stacksTo(1).component(SPEED, 0));
    }

    public static ItemStack create(int speed, boolean jumpy) {
        var stack = new ItemStack(ThingsItems.SOCKS);
        stack.set(SPEED, speed);
        if (jumpy) stack.set(JUMPY_AND_ENABLED, true);
        return stack;
    }

    @Override
    public com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, AttributeModifier>
            getModifiers(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer, net.minecraft.resources.Identifier id) {
        var modifiers = super.getModifiers(stack, reference, wearer, id);
        if (stack.has(JUMPY_AND_ENABLED)) {
            modifiers.put(Attributes.STEP_HEIGHT, new AttributeModifier(id, .45, AttributeModifier.Operation.ADD_VALUE));
        }
        return modifiers;
    }

    @Override
    public void tick(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        if (!(reference.entity() instanceof Player player)) return;

        final var sockData = Things.sockData(player);

        sockData.jumpySocksEquipped = stack.has(JUMPY_AND_ENABLED);
        if (player.level().isClientSide()) return;

        sockData.updateSockSpeed(reference.index(), stack.get(SPEED) + 1);

        if (!sockData.jumpySocksEquipped || !stack.getOrDefault(JUMPY_AND_ENABLED, true)) return;
        player.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 5, 1, true, false, true));
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext reference, net.minecraft.world.entity.LivingEntity wearer) {
        var entity = reference.entity();

        if (entity instanceof Player player) Things.sockData(player).jumpySocksEquipped = false;

        if (!(entity instanceof ServerPlayer player)) return;
        int speed = stack.get(SPEED);

        Things.sockData(player).modifySpeed(-Things.CONFIG.sockPerLevelSpeedAmplifier() * (speed + 1));
        Things.sockData(player).clearSockSpeed(reference.index());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void append(List<Component> tooltip) {
        this.appendWrapped(tooltip, Component.translatable(this.tooltipTranslationKey(), ThingsClient.TOGGLE_SOCKS_JUMP_BOOST.getTranslatedKeyMessage()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltips, TooltipFlag tooltipType) {
        var extraTooltips = new ArrayList<Component>();

        tryAppend(extraTooltips);

        if (stack.has(JUMPY_AND_ENABLED)) {
            extraTooltips.add(Component.literal("↑ ").withStyle(style -> style.withColor(!stack.get(JUMPY_AND_ENABLED) ? 0xAAAAAA : 0x34d49c))
                    .append(Component.translatable("item.things.socks.jumpy").withStyle(ChatFormatting.GRAY)));
        }

        int speed = stack.get(SPEED);
        if (speed < 3) {
            extraTooltips.add(Component.literal("☄ ").withStyle(style -> style.withColor(0x34b1d4))
                    .append(Component.translatable("item.things.socks.speed_" + speed).withStyle(ChatFormatting.GRAY)));
        } else {
            extraTooltips.add(Component.literal("☄ ").withStyle(style -> style.withColor(0x34b1d4))
                    .append(Component.translatable("item.things.socks.speed_illegal").withStyle(ChatFormatting.RED))
                    .append(Component.literal(" (" + speed + ")").withStyle(ChatFormatting.RED)));
        }

        extraTooltips.add(Component.literal(" "));

        extraTooltips.forEach(tooltips);
    }
}
