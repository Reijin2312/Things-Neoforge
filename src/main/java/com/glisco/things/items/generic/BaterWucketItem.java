package com.glisco.things.items.generic;

import net.minecraft.world.item.Item;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;

public class BaterWucketItem extends BucketItem {

    public BaterWucketItem() {
        super(() -> Fluids.WATER, new Item.Properties().stacksTo(1));
    }

    @Override
    public ICapabilityProvider initCapabilities(ItemStack stack, @Nullable CompoundTag nbt) {
        return new ICapabilityProvider() {
            private final LazyOptional<IFluidHandlerItem> water = LazyOptional.of(() -> new WucketFluidHandler(stack));

            @Override
            public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
                return ForgeCapabilities.FLUID_HANDLER_ITEM.orEmpty(capability, water);
            }
        };
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    public static void registerCauldronBehavior() {
        CauldronInteraction.EMPTY.put(ThingsItems.BATER_WUCKET, (state, world, pos, player, hand, stack) -> {
            if (world.isClientSide) return InteractionResult.SUCCESS;

            world.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            world.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            world.gameEvent(null, GameEvent.FLUID_PLACE, pos);

            return InteractionResult.CONSUME;
        });
    }
}
