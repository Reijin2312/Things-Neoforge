package com.glisco.things.items.generic;

import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Read-only tank for the reusable Things buckets. */
public record WucketFluidHandler(boolean infiniteWater) implements ResourceHandler<FluidResource> {
    private static final FluidResource WATER = FluidResource.of(Fluids.WATER);

    @Override
    public int size() { return 1; }

    @Override
    public FluidResource getResource(int tank) {
        return tank == 0 && infiniteWater ? WATER : FluidResource.EMPTY;
    }

    @Override
    public long getAmountAsLong(int tank) {
        return tank == 0 && infiniteWater ? FluidType.BUCKET_VOLUME : 0;
    }

    @Override
    public long getCapacityAsLong(int tank, FluidResource resource) {
        return tank == 0 ? FluidType.BUCKET_VOLUME : 0;
    }

    @Override
    public boolean isValid(int tank, FluidResource resource) {
        return tank == 0 && infiniteWater && WATER.equals(resource);
    }

    @Override
    public int insert(int tank, FluidResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public int extract(int tank, FluidResource resource, int amount, TransactionContext transaction) {
        return isValid(tank, resource) ? Math.clamp(amount, 0, FluidType.BUCKET_VOLUME) : 0;
    }
}
