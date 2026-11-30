package com.glisco.things.items.generic;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import com.glisco.things.items.ItemWithExtendableTooltip;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DisplacementTomeItem extends ItemWithExtendableTooltip {

    public static final DataComponentType<Integer> FUEL = DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build();

    public static final DataComponentType<ImmutableMap<String, Target>> TARGETS = DataComponentType.<ImmutableMap<String, Target>>builder()
                    .persistent(Codec.unboundedMap(Codec.STRING, Target.CODEC).xmap(ImmutableMap::copyOf, map -> map))
                    .build();

    public DisplacementTomeItem(Item.Properties properties) {
        super(properties.stacksTo(1)
                .component(TARGETS, ImmutableMap.of())
                .component(FUEL, 0));
    }

    public static void storeTeleportTargetInBook(ItemStack stack, Target target, String name, boolean replaceIfExisting) {
        var targets = new HashMap<>(stack.get(TARGETS));

        if (targets.containsKey(name) && !replaceIfExisting) {
            throw new IllegalStateException("Teleport point '" + name + "' already exists and replaceIfExisting was not set");
        }

        targets.put(name, target);
        stack.set(TARGETS, ImmutableMap.copyOf(targets));
    }

    public static void addFuel(ItemStack stack, int fuel) {
        stack.update(FUEL, 0, f -> f + fuel);
    }

    public static boolean deletePoint(ItemStack stack, String name) {
        Map<String, Target> targets = stack.get(TARGETS);
        if (!targets.containsKey(name)) return false;

        targets = new HashMap<>(targets);
        targets.remove(name);

        stack.set(TARGETS, ImmutableMap.copyOf(targets));
        return true;
    }

    public static boolean rename(ItemStack stack, String data) {
        int separator = data.indexOf(':');
        if (separator < 1 || separator != data.lastIndexOf(':')) return false;
        String name = data.substring(0, separator);
        String newName = data.substring(separator + 1);
        if (!isValidTargetName(newName)) return false;

        Map<String, Target> targets = stack.getOrDefault(TARGETS, ImmutableMap.of());
        if (!targets.containsKey(name) || targets.containsKey(newName)) return false;

        targets = new HashMap<>(targets);

        targets.put(newName, targets.get(name));
        targets.remove(name);

        stack.set(TARGETS, ImmutableMap.copyOf(targets));
        return true;
    }

    public static boolean isValidTargetName(String name) {
        return !name.isBlank() && name.length() <= 64 && name.indexOf(':') == -1;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
        if (clickType != ClickAction.SECONDARY) return false;

        var slotStack = slot.getItem();
        if (!slotStack.is(Things.DISPLACEMENT_TOME_FUELS)) return false;

        addFuel(stack, slotStack.getCount());
        slot.setByPlayer(ItemStack.EMPTY);

        player.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, .5f, 2f);

        return true;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        if (user instanceof ServerPlayer) {
            user.openMenu(new SimpleMenuProvider((i, playerInventory, playerEntity) ->
                    new DisplacementTomeScreenHandler(i, playerInventory, user.getItemInHand(hand)), user.getItemInHand(hand).getHoverName()));
            ThingsNetwork.sendToPlayer((ServerPlayer) user, new DisplacementTomeScreenHandler.UpdateClientPacket(user.getItemInHand(hand)));
        } else {
            user.playSound(SoundEvents.BOOK_PAGE_TURN, 1, 1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag type) {
        tooltip.accept(Component.translatable("item.things.displacement_tome.tooltip.charges", stack.get(FUEL)));
        super.appendHoverText(stack, context, display, tooltip, type);
    }

    public record Target(BlockPos pos, ResourceKey<Level> world, float headYaw, float headPitch) {

        public static final Codec<Target> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.xmap(BlockPos::of, BlockPos::asLong).fieldOf("Pos").forGetter(Target::pos),
                Identifier.CODEC.xmap(id -> ResourceKey.create(Registries.DIMENSION, id), ResourceKey::identifier)
                        .fieldOf("World").forGetter(Target::world),
                Codec.FLOAT.fieldOf("HeadYaw").forGetter(Target::headYaw),
                Codec.FLOAT.fieldOf("HeadPitch").forGetter(Target::headPitch)
        ).apply(instance, Target::new));

        public boolean teleportPlayer(ServerPlayer player) {
            var destination = player.level().getServer().getLevel(this.world);
            if (destination == null || !destination.isInWorldBounds(this.pos)) return false;
            Vec3 landing = Vec3.atCenterOf(pos);
            return player.teleportTo(destination, landing.x, landing.y, landing.z,
                    java.util.Set.of(), headYaw, headPitch, true);
        }

        public static Target fromPlayer(ServerPlayer player) {
            return new Target(player.blockPosition(), player.level().dimension(), player.yHeadRot, player.getXRot());
        }
    }

    public static float pageModel(ItemStack stack) {
        int size = stack.getOrDefault(TARGETS, ImmutableMap.of()).size();
        return size == 0 ? 0 : size < 4 ? 1 : 2;
    }
}
