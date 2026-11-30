package com.glisco.things.items.trinkets;

import com.glisco.things.misc.LegacyItemData;
import com.glisco.things.Things;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.mixin.ItemUsageContextAccessor;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.vertex.PoseStack;
import top.theillusivec4.curios.api.SlotContext;
import com.glisco.things.compat.curios.ThingsCurioItem;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public class AgglomerationItem extends ThingsCurioItem implements ICurioRenderer {

    public static final String SELECTED_TRINKET_KEY = "SelectedTrinket";
    public static final String ITEMS_KEY = "Items";

    private final static LoadingCache<ItemStack, StackData> CACHE = CacheBuilder.newBuilder()
            .concurrencyLevel(1)
            .maximumSize(200)
            .weakKeys()
            .build(CacheLoader.from(StackData::new));

    public AgglomerationItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static List<ItemStack> contents(ItemStack stack) {
        return List.copyOf(getDataFor(stack).subStacks);
    }

    //--------

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack otherStack, Slot slot, ClickAction clickType, Player player, SlotAccess cursorStackReference) {
        return getStackAndRun(stack, player, innerStack -> {
            return innerStack.overrideOtherStackedOnMe(ItemStack.EMPTY, slot, clickType, player, cursorStackReference);
        });
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return getStackAndRun(context.getItemInHand(), context.getPlayer(), innerStack -> {
            return innerStack.useOn(new UseOnContext(context.getLevel(), context.getPlayer(), context.getHand(), innerStack, ((ItemUsageContextAccessor)context).things$getHitResult()));
        });
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        return getStackAndRun(stack, user instanceof Player player ? player : null, innerStack -> {
            return innerStack.finishUsingItem(world, user);
        });
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
        return getStackAndRun(stack, player, innerStack -> innerStack.overrideStackedOnOther(slot, clickType, player));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof Player player)) return false;
        return getStackAndRun(stack, player, innerStack -> {
            innerStack.hurtEnemy(target, player);

            return true;
        });
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!(miner instanceof Player player)) return false;
        return getStackAndRun(stack, player, innerStack -> {
            innerStack.mineBlock(world, state, pos, player);

            return true;
        });
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        return getStackAndRun(stack, user, innerStack -> innerStack.interactLivingEntity(user, entity, hand));
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return getStackAndRun(stack, null, ItemStack::useOnRelease);
    }

    //--------

    public <T> T getStackAndRun(ItemStack stack, Player player, Function<ItemStack, T> methodPassthru){
        var data = getDataFor(stack);
        var selectedTrinket = LegacyItemData.getByte(stack, SELECTED_TRINKET_KEY);

        if (selectedTrinket < 0 || selectedTrinket >= data.subStacks.size()) return methodPassthru.apply(ItemStack.EMPTY);
        T value = methodPassthru.apply(data.subStacks.get(selectedTrinket));
        data.updateStackIfNeeded(selectedTrinket, player);

        return value;
    }

    public static void scrollSelectedStack(ItemStack stack){
        LegacyItemData.put(stack, SELECTED_TRINKET_KEY, (byte) (LegacyItemData.has(stack, SELECTED_TRINKET_KEY) && LegacyItemData.getByte(stack, SELECTED_TRINKET_KEY) == 0 ? 1 : 0));
    }

    private static StackData getDataFor(ItemStack stack) {
        StackData data = CACHE.getUnchecked(stack);

        if (data.isInvalid()) {
            CACHE.refresh(stack);
            data = CACHE.getUnchecked(stack);
        }

        return data;
    }

    public static ItemStack createStack(ItemStack... items) {
        ItemStack stack = new ItemStack(ThingsItems.AGGLOMERATION, 1);

        ListTag itemsTag = new ListTag();
        LegacyItemData.put(stack, ITEMS_KEY, itemsTag);

        for (ItemStack itemStack : items) {
            itemsTag.add(itemStack.save(new CompoundTag()));
        }

        LegacyItemData.put(stack, SELECTED_TRINKET_KEY, (byte) 0);

        return stack;
    }

    public static List<ItemStack> getStacks(ItemStack stack) {
        return getDataFor(stack).subStacks;
    }

    public static boolean hasStack(ItemStack stack, Predicate<ItemStack> predicate) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            var subStack = data.subStacks.get(i);

            if (predicate.test(subStack)) {
                return true;
            }

            if (subStack.is(ThingsItems.AGGLOMERATION) && hasStack(subStack, predicate)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        var data = getDataFor(user.getItemInHand(hand));
        for (var stack : data.subStacks) {
            if (stack.isEmpty()) {
                var cake = new ItemStack(Items.CAKE);
                cake.setHoverName(Component.translatable("item.things.consolation_cake"));

                user.getInventory().placeItemBackInInventory(cake);
                return InteractionResultHolder.success(ItemStack.EMPTY);
            }
        }

        return super.use(world, user, hand);
    }

    @Override
    public void onEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            CuriosApi.getCurio(subStack).ifPresent(curio -> curio.onEquip(slot, ItemStack.EMPTY));

            data.updateStackIfNeeded(i, entity);
        }
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            CuriosApi.getCurio(subStack).ifPresent(curio -> curio.onUnequip(slot, ItemStack.EMPTY));

            data.updateStackIfNeeded(i, entity);
        }
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity entity) {
        super.tick(stack, slot, entity);

        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            CuriosApi.getCurio(subStack).ifPresent(curio -> curio.curioTick(slot));

            data.updateStackIfNeeded(i, entity);
        }
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            if (!CuriosApi.isStackValid(slot, subStack)) {
                return false;
            }

            if (!CuriosApi.getCurio(subStack).map(curio -> curio.canEquip(slot)).orElse(true)) {
                return false;
            }
        }

        return super.canEquip(stack, slot, entity);
    }

    @Override
    public boolean canUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            if (!CuriosApi.getCurio(subStack).map(curio -> curio.canUnequip(slot)).orElse(true)) {
                return false;
            }
        }

        return super.canUnequip(stack, slot, entity);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getModifiers(ItemStack stack, SlotContext slot, LivingEntity entity, UUID uuid) {
        var modifiers = super.getModifiers(stack, slot, entity, uuid);

        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            modifiers.putAll(CuriosApi.getAttributeModifiers(slot, uuid, subStack));
        }

        return modifiers;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            ItemStack stack, SlotContext slotReference, PoseStack matrices, RenderLayerParent<T, M> parent,
            MultiBufferSource vertexConsumers, int light, float limbAngle, float limbDistance,
            float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if (!Things.CONFIG.renderTrinkets() || !Things.CONFIG.renderAgglomerationTrinket()) return;

        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            ItemStack subStack = data.subStacks.get(i);

            var renderer = CuriosRendererRegistry.getRenderer(subStack.getItem()).orElse(null);

            if (renderer != null) {
                matrices.pushPose();
                renderer.render(subStack, slotReference, matrices, parent, vertexConsumers, light, limbAngle, limbDistance, tickDelta, animationProgress, headYaw, headPitch);
                matrices.popPose();
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        var data = getDataFor(stack);

        for (int i = 0; i < data.subStacks.size(); i++) {
            var subTooltip = data.subStacks.get(i).getTooltipLines(null, context);

            for (int j = 0; j < subTooltip.size(); j++) {
                if (j == 0) {
                    tooltip.add(Component.literal(stack.hasTag() && LegacyItemData.getByte(stack, SELECTED_TRINKET_KEY) == i ? "> " : "• ").append(subTooltip.get(j)));
                } else {
                    tooltip.add(Component.literal("  ").append(subTooltip.get(j)));
                }
            }
        }

        for (var subStack : data.subStacks) {
            if (!subStack.isEmpty()) continue;
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("item.things.consolation_cake.hint"));
        }
    }

    private static class StackData {
        private final ItemStack stack;
        private final List<ItemStack> subStacks = new ArrayList<>();
        private final List<ItemStack> defensiveCopies = new ArrayList<>();
        private CompoundTag defensiveNbtData;

        public StackData(ItemStack stack) {
            this.stack = stack;

            if (stack.hasTag()) {
                this.defensiveNbtData = stack.getTag().copy();

                var itemsTag = LegacyItemData.getCompounds(stack, ITEMS_KEY);

                for (int i = 0; i < itemsTag.size(); i++) {
                    ItemStack subStack = ItemStack.of(itemsTag.getCompound(i));

                    subStacks.add(subStack);
                    defensiveCopies.add(subStack.copy());
                }
            }
        }

        public boolean isInvalid() {
            return !Objects.equals(stack.getTag(), defensiveNbtData);
        }

        public void updateStackIfNeeded(int idx, LivingEntity entity) {
            if (ItemStack.matches(subStacks.get(idx), defensiveCopies.get(idx))) return;
            if (subStacks.get(idx).is(Items.AIR) && entity instanceof ServerPlayer player) {
                Things.AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION.trigger(player);
            }

            defensiveCopies.set(idx, subStacks.get(idx).copy());

            var itemsTag = LegacyItemData.getCompounds(stack, ITEMS_KEY);
            itemsTag.set(idx, subStacks.get(idx).save(new CompoundTag()));

            defensiveNbtData = stack.getTag().copy();
        }
    }

    public static record ScrollHandStackTrinket(boolean mainHandStack){

        public static void scrollItemStack(ScrollHandStackTrinket message, ServerPlayer player){
            if (!player.isSecondaryUseActive()) return;
            var stack = message.mainHandStack ? player.getMainHandItem() : player.getOffhandItem();
            if (!stack.is(ThingsItems.AGGLOMERATION) || !LegacyItemData.has(stack, ITEMS_KEY)) return;

            AgglomerationItem.scrollSelectedStack(stack);

            var data = AgglomerationItem.getDataFor(stack);

            int selected = LegacyItemData.getByte(stack, SELECTED_TRINKET_KEY);
            if (selected >= 0 && selected < data.subStacks.size()) {
                player.displayClientMessage(Component.literal("> ").append(data.subStacks.get(selected).getHoverName()), true);
            }
        }
    }

    public static record ScrollStackFromSlotTrinket(boolean fromPlayerInv, int slotId){

        public static void scrollItemStack(ScrollStackFromSlotTrinket message, ServerPlayer player){
            if (!Things.CONFIG.enableAgglomerationInvScrollSelection() || message.slotId < 0) return;
            ItemStack stack;
            if (message.fromPlayerInv) {
                if (!player.getAbilities().instabuild || message.slotId >= 9) return;
                stack = player.getInventory().getItem(message.slotId);
            } else {
                if (message.slotId >= player.containerMenu.slots.size()) return;
                stack = player.containerMenu.getSlot(message.slotId).getItem();
            }
            if (stack.is(ThingsItems.AGGLOMERATION) && LegacyItemData.has(stack, ITEMS_KEY)) scrollSelectedStack(stack);
        }
    }
}
