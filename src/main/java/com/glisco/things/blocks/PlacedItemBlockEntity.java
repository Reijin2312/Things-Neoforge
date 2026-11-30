package com.glisco.things.blocks;

import io.wispforest.owo.ops.WorldOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlacedItemBlockEntity extends BlockEntity {

    private @NotNull ItemStack item = ItemStack.EMPTY;
    private int rotation = 0;

    public PlacedItemBlockEntity(BlockPos pos, BlockState state) {
        super(ThingsBlocks.PLACED_ITEM_BLOCK_ENTITY, pos, state);
    }

    public void setItem(@NotNull ItemStack item) {
        this.item = item;
        this.setChanged();
    }

    public @NotNull ItemStack getItem() {
        return item;
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        if (!item.isEmpty()) {
            tag.put("item", item.save(registries));
        }
        tag.putInt("rotation", rotation);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        this.item = ItemStack.parseOptional(registries, tag.getCompound("item"));
        this.rotation = tag.getInt("rotation");
    }

    @Override
    public void setChanged() {
        super.setChanged();
        WorldOps.updateIfOnServer(level, worldPosition);
    }

    public int getRotation() {
        return rotation;
    }

    public void setRotation(int rotation) {
        this.rotation = rotation;
        if (this.rotation > 7) this.rotation = 0;
        if (this.rotation < 0) this.rotation = 7;
        this.setChanged();
    }

    public void changeRotation(boolean direction) {
        setRotation(direction ? rotation + 1 : rotation - 1);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        this.saveAdditional(tag, registries);
        return tag;
    }
}
