package com.glisco.things.items.generic;

import net.minecraft.world.item.Item;
import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.Things;
import com.glisco.things.items.ItemWithExtendableTooltip;
import com.glisco.things.mixin.access.ContainerLockAccessor;
import com.glisco.things.mixin.access.LockableContainerBlockEntityAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.LockCode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

public class ContainerKeyItem extends ItemWithExtendableTooltip {

    private static final String LOCK_KEY = "Lock";

    public ContainerKeyItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    public InteractionResult useOn(UseOnContext context) {
        if (!context.getPlayer().isShiftKeyDown()) return InteractionResult.PASS;

        createKey(context.getItemInHand(), context.getLevel().random);

        Level world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        if (!(world.getBlockEntity(pos) instanceof BaseContainerBlockEntity)) return InteractionResult.PASS;

        String existingLock = getExistingLock(world, pos);

        if (existingLock.isEmpty()) {
            setLock((BaseContainerBlockEntity) world.getBlockEntity(pos), String.valueOf(LegacyItemData.getInt(stack, LOCK_KEY)));

            if (world.isClientSide) {
                sendLockedState(context, true);
            }

            return InteractionResult.SUCCESS;
        } else if (existingLock.equals(String.valueOf(LegacyItemData.getInt(stack, LOCK_KEY)))) {
            setLock((BaseContainerBlockEntity) world.getBlockEntity(pos), "");

            if (world.isClientSide) {
                sendLockedState(context, false);
            }

            return InteractionResult.SUCCESS;
        } else {

            if (world.isClientSide) {
                context.getPlayer().playSound(SoundEvents.CHEST_LOCKED, 1, 1);

                MutableComponent containerName =
                        (MutableComponent) ((BaseContainerBlockEntity) context.getLevel().getBlockEntity(context.getClickedPos())).getDisplayName();
                context.getPlayer().displayClientMessage(containerName.append(Component.literal(" is locked with another key!")), true);
            }

            return InteractionResult.SUCCESS;
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
        createKey(stack, world.random);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        if (LegacyItemData.has(stack, LOCK_KEY)) {
            tooltip.add(Component.literal("§9Key: §7#" + Integer.toHexString(LegacyItemData.getInt(stack, LOCK_KEY))));
        }

        super.appendHoverText(stack, world, tooltip, context);
    }

    private static void createKey(ItemStack stack, RandomSource random) {
        if (LegacyItemData.has(stack, LOCK_KEY)) return;
        LegacyItemData.put(stack, LOCK_KEY, random.nextInt(200000));
    }

    private static String getExistingLock(Level world, BlockPos pos) {
        final var blockEntity = world.getBlockEntity(pos);
        String existingLock = getKey(blockEntity);

        var chestNeighbor = maybeGetOtherChest(blockEntity);
        if (existingLock.isEmpty() && chestNeighbor != null) {
            if (getKey(chestNeighbor).isEmpty()) return existingLock;

            return getKey(chestNeighbor);
        }

        return existingLock;
    }

    private static void sendLockedState(UseOnContext ctx, boolean locked) {
        ctx.getPlayer().playSound(SoundEvents.CHEST_LOCKED, 1, 1);

        MutableComponent containerName = (MutableComponent) ((BaseContainerBlockEntity) ctx.getLevel().getBlockEntity(ctx.getClickedPos())).getDisplayName();
        ctx.getPlayer().displayClientMessage(containerName.append(Component.literal(locked ? " locked!" : " unlocked!")), true);
    }

    private static void setLock(BaseContainerBlockEntity entity, String lock) {
        CompoundTag lockNbt = new CompoundTag();
        lockNbt.putString("Lock", lock);

        LockCode containerLock = lock.isEmpty() ? LockCode.NO_LOCK : LockCode.fromTag(lockNbt);

        ((LockableContainerBlockEntityAccessor) entity).things$setLock(containerLock);
        final var doubleChestNeighbor = maybeGetOtherChest(entity);
        if (doubleChestNeighbor == null) return;

        ((LockableContainerBlockEntityAccessor) doubleChestNeighbor).things$setLock(containerLock);
    }

    private static String getKey(BlockEntity be) {
        return ((ContainerLockAccessor) ((LockableContainerBlockEntityAccessor) be).things$getLock()).things$getKey();
    }

    @SuppressWarnings("ConstantConditions")
    private static @Nullable ChestBlockEntity maybeGetOtherChest(BlockEntity potentialChest) {
        if (!(potentialChest instanceof ChestBlockEntity)) return null;
        if (potentialChest.getBlockState().getValue(BlockStateProperties.CHEST_TYPE) == ChestType.SINGLE) return null;
        return (ChestBlockEntity) potentialChest.getLevel().getBlockEntity(potentialChest.getBlockPos().relative(ChestBlock.getConnectedDirection(potentialChest.getBlockState())));
    }
}
