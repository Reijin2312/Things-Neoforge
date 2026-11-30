package com.glisco.things.items.generic;

import net.minecraft.world.item.Item;
import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import com.glisco.things.items.ItemWithExtendableTooltip;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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

    public static final String FUEL = "Fuel";
    public static final String TARGETS = "Targets";

    public DisplacementTomeItem() {
        super(new Item.Properties().stacksTo(1));
    }

    public static void storeTeleportTargetInBook(ItemStack stack, Target target, String name, boolean replaceIfExisting) {
        var targets = LegacyItemData.getCompound(stack, TARGETS);

        if (targets.contains(name) && !replaceIfExisting) {
            throw new IllegalArgumentException("Teleport point '" + name + "' already exists and replaceIfExisting was not set");
        }

        target.put(targets, name);
        LegacyItemData.put(stack, TARGETS, targets);
    }

    public static void addFuel(ItemStack stack, int fuel) {
        LegacyItemData.put(stack, FUEL, LegacyItemData.getInt(stack, FUEL) + fuel);
    }

    public static boolean deletePoint(ItemStack stack, String name) {
        var targets = LegacyItemData.getCompound(stack, TARGETS);
        if (!targets.contains(name)) return false;
        targets.remove(name);
        return true;
    }

    public static boolean rename(ItemStack stack, String data) {
        var names = data.split(":", -1);
        if (names.length != 2 || names[0].isBlank() || names[1].isBlank() || names[1].length() > 64) return false;
        String name = names[0];
        String newName = names[1];

        var targets = LegacyItemData.getCompound(stack, TARGETS);
        if (!targets.contains(name) || targets.contains(newName)) return false;
        targets.put(newName, targets.get(name));
        targets.remove(name);
        return true;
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
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        user.openMenu(new SimpleMenuProvider((i, playerInventory, playerEntity) ->
                new DisplacementTomeScreenHandler(i, playerInventory, user.getItemInHand(hand)), Component.literal("help")));

        if (user instanceof ServerPlayer) {
            ThingsNetwork.sendToPlayer((ServerPlayer) user, new DisplacementTomeScreenHandler.UpdateClientPacket(user.getItemInHand(hand)));
        } else {
            user.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1);
        }

        return InteractionResultHolder.success(user.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        tooltip.add(Component.translatable("item.things.displacement_tome.tooltip.charges", LegacyItemData.getInt(stack, FUEL, 0)));
        super.appendHoverText(stack, world, tooltip, context);
    }

    public record Target(BlockPos pos, ResourceKey<Level> world, float headYaw, float headPitch) {

        public boolean teleportPlayer(ServerPlayer player) {
            var destination = player.serverLevel().getServer().getLevel(world);
            if (destination == null) return false;
            Vec3 position = Vec3.atCenterOf(pos);
            player.teleportTo(destination, position.x, position.y, position.z, headYaw, headPitch);
            return true;
        }

        public static Target fromPlayer(ServerPlayer player) {
            return new Target(player.blockPosition(), player.level().dimension(), player.yHeadRot, player.getXRot());
        }

        public void put(CompoundTag compound, String key) {
            var nbt = new CompoundTag();
            nbt.putLong("Pos", this.pos.asLong());
            nbt.putString("World", this.world.location().toString());
            nbt.putFloat("HeadYaw", this.headYaw);
            nbt.putFloat("HeadPitch", this.headPitch);
            compound.put(key, nbt);
        }

        public static Target get(CompoundTag compound, String key) {
            var nbt = compound.getCompound(key);
            return new Target(
                    BlockPos.of(nbt.getLong("Pos")),
                    ResourceKey.create(Registries.DIMENSION, new ResourceLocation(nbt.getString("World"))),
                    nbt.getFloat("HeadYaw"),
                    nbt.getFloat("HeadPitch")
            );
        }
    }

    public static class PredicateProvider implements ClampedItemPropertyFunction {
        @Override
        public float call(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
            int size = LegacyItemData.getCompound(stack, TARGETS).size();
            if (size == 0) {
                return 0;
            } else if (size < 4) {
                return 1;
            } else {
                return 2;
            }
        }

        @Override
        public float unclampedCall(ItemStack stack, @Nullable ClientLevel world, @Nullable LivingEntity entity, int seed) {
            return call(stack, world, entity, seed);
        }
    }
}
