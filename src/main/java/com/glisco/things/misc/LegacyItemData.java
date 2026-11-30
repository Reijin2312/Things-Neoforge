package com.glisco.things.misc;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** Accesses Things' 1.20.1 stack data with the original NBT keys and tag types. */
public final class LegacyItemData {
    private LegacyItemData() {}

    private static CompoundTag data(ItemStack stack) {
        var tag = stack.getTag();
        return tag == null ? new CompoundTag() : tag;
    }

    public static boolean has(ItemStack stack, String key) {
        return has(data(stack), key);
    }

    public static boolean has(CompoundTag tag, String key) {
        return tag != null && tag.contains(key);
    }

    public static int getInt(ItemStack stack, String key) {
        return getInt(data(stack), key);
    }

    public static int getInt(ItemStack stack, String key, int fallback) {
        CompoundTag tag = data(stack);
        return tag.contains(key, Tag.TAG_ANY_NUMERIC) ? tag.getInt(key) : fallback;
    }

    public static int getInt(CompoundTag tag, String key) {
        return tag == null ? 0 : tag.getInt(key);
    }

    public static boolean getBoolean(ItemStack stack, String key) {
        return getBoolean(data(stack), key);
    }

    public static boolean getBoolean(ItemStack stack, String key, boolean fallback) {
        return has(stack, key) ? getBoolean(stack, key) : fallback;
    }

    public static boolean getBoolean(CompoundTag tag, String key) {
        return tag != null && tag.getBoolean(key);
    }

    public static byte getByte(ItemStack stack, String key) {
        return data(stack).getByte(key);
    }

    public static CompoundTag getCompound(ItemStack stack, String key) {
        return getCompound(data(stack), key);
    }

    public static CompoundTag getCompound(CompoundTag tag, String key) {
        return tag == null ? new CompoundTag() : tag.getCompound(key);
    }

    public static ListTag getCompounds(ItemStack stack, String key) {
        return data(stack).getList(key, Tag.TAG_COMPOUND);
    }

    public static void put(ItemStack stack, String key, int value) {
        stack.getOrCreateTag().putInt(key, value);
    }

    public static void put(ItemStack stack, String key, boolean value) {
        put(stack.getOrCreateTag(), key, value);
    }

    public static void put(CompoundTag tag, String key, boolean value) {
        tag.putBoolean(key, value);
    }

    public static void put(ItemStack stack, String key, byte value) {
        stack.getOrCreateTag().putByte(key, value);
    }

    public static void put(ItemStack stack, String key, Tag value) {
        stack.getOrCreateTag().put(key, value);
    }
}
