package com.glisco.things.items.generic;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** Fluid capability for the two buckets that intentionally never change their contents. */
public record WucketFluidHandler(ItemStack container, boolean infiniteWater) implements IFluidHandlerItem {
    @Override
    public ItemStack getContainer() {
        return container;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return tank == 0 && infiniteWater ? new FluidStack(Fluids.WATER, FluidType.BUCKET_VOLUME) : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return tank == 0 ? FluidType.BUCKET_VOLUME : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack resource) {
        return tank == 0 && infiniteWater && FluidStack.isSameFluidSameComponents(resource, getFluidInTank(0));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return 0;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return isFluidValid(0, resource) ? drain(resource.getAmount(), action) : FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (!infiniteWater || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        return new FluidStack(Fluids.WATER, Math.min(maxDrain, FluidType.BUCKET_VOLUME));
    }
}
