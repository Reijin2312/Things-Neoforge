package com.glisco.things.items.trinkets;

import com.glisco.things.Things;
import com.glisco.things.compat.curios.ThingsCurioItem;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import com.google.common.collect.Multimap;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.mixin.ItemUsageContextAccessor;
import com.glisco.things.text.AgglomerationTooltipData;
import com.glisco.things.text.TooltipComponentText;
import com.mojang.blaze3d.vertex.PoseStack;
import com.glisco.things.ThingsNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.client.model.EntityModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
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
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class AgglomerationItem extends ThingsCurioItem {
    public static final DataComponentType<List<ItemStack>> CONTENTS = DataComponentType.<List<ItemStack>>builder()
            .persistent(ItemStack.OPTIONAL_CODEC.listOf())
            .networkSynchronized(ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list()))
            .build();

    public static List<ItemStack> contents(ItemStack stack) {
        return stack.getOrDefault(CONTENTS, List.of());
    }

    public AgglomerationItem(Item.Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    //--------

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack otherStack, Slot slot, ClickAction clickType, Player player, SlotAccess cursorStackReference) {
        return getStackAndRun(stack, player, innerStack -> {
            return innerStack.overrideOtherStackedOnMe(ItemStack.EMPTY, slot, clickType, player, cursorStackReference);
        }, () -> false);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return getStackAndRun(context.getItemInHand(), context.getPlayer(), innerStack -> {
            return innerStack.useOn(new UseOnContext(context.getLevel(), context.getPlayer(), context.getHand(), innerStack, ((ItemUsageContextAccessor)context).things$getHitResult()));
        }, () -> InteractionResult.FAIL);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        return getStackAndRun(stack, user instanceof Player player ? player : null, innerStack -> {
            return innerStack.finishUsingItem(world, user);
        }, () -> stack);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
        return getStackAndRun(stack, player, innerStack -> innerStack.overrideStackedOnOther(slot, clickType, player), () -> false);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker instanceof Player)) return;
        getStackAndRun(stack, attacker instanceof Player player ? player : null, innerStack -> {
            innerStack.hurtEnemy(target, ((Player) attacker));

            return true;
        }, () -> false);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!(miner instanceof Player)) return false;
        return getStackAndRun(stack, miner instanceof Player player ? player : null, innerStack -> {
            innerStack.mineBlock(world, state, pos, ((Player) miner));

            return true;
        }, () -> false);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player user, LivingEntity entity, InteractionHand hand) {
        return getStackAndRun(stack, user, innerStack -> innerStack.interactLivingEntity(user, entity, hand), () -> InteractionResult.FAIL);
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return getStackAndRun(stack, null, ItemStack::useOnRelease, () -> false);
    }

    public <T> T getStackAndRun(ItemStack stack, Player player, Function<ItemStack, T> methodPassthru, Supplier<T> error){
        int index = getSelectedIndex(stack);
        var inner = contents(stack);
        if (index < 0 || index >= inner.size()) return error.get();
        var selected = inner.get(index).copy();
        T result = methodPassthru.apply(selected);
        replaceIfChanged(stack, index, selected, player);
        return result;
    }

    private static void replaceIfChanged(ItemStack holder, int index, ItemStack inner, @Nullable LivingEntity wearer) {
        var contents = contents(holder);
        var previous = contents.get(index);
        if (ItemStack.matches(previous, inner)) return;
        var updated = new ArrayList<>(contents);
        updated.set(index, inner.copy());
        holder.set(CONTENTS, List.copyOf(updated));
        if (!previous.isEmpty() && inner.isEmpty() && wearer instanceof ServerPlayer player) {
            Things.AN_AMAZINGLY_EXPENSIVE_MISTAKE_CRITERION.trigger(player);
        }
    }

    //--------

    public static void scrollSelectedStack(ItemStack stack){
        stack.update(SelectedStackComponent.COMPONENT_TYPE, SelectedStackComponent.DEFAULT, component -> {
            return new SelectedStackComponent(component.index() == 0 ? 1 : 0);
        });
    }

    public static int getSelectedIndex(ItemStack stack) {
        return stack.getOrDefault(SelectedStackComponent.COMPONENT_TYPE, SelectedStackComponent.DEFAULT).index();
    }

    public static ItemStack createStack(ItemStack... items) {
        var stack = new ItemStack(ThingsItems.AGGLOMERATION, 1);

        stack.set(CONTENTS, Arrays.stream(items).map(ItemStack::copy).toList());
        stack.set(SelectedStackComponent.COMPONENT_TYPE, new SelectedStackComponent((byte) 0));

        return stack;
    }

    @Override
    public InteractionResult use(Level world, Player user, InteractionHand hand) {
        var stack = user.getItemInHand(hand);
        if (contents(stack).stream().anyMatch(ItemStack::isEmpty)) {
            var cake = new ItemStack(Items.CAKE);
            cake.set(DataComponents.ITEM_NAME, Component.translatable("item.things.consolation_cake"));
            if (!world.isClientSide()) user.getInventory().placeItemBackInInventory(cake, net.minecraft.util.Prediction.SERVER_ONLY);
            return InteractionResult.SUCCESS.heldItemTransformedTo(ItemStack.EMPTY);
        }
        return getStackAndRun(stack, user, accessory -> accessory.use(world, user, hand), () -> InteractionResult.PASS);
    }

    @Override
    public boolean canEquip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        var accessories = contents(stack);
        return !accessories.isEmpty() && accessories.stream().allMatch(accessory -> !accessory.isEmpty()
                && CuriosApi.isStackValid(slot, accessory)
                && CuriosApi.getCurio(accessory).map(curio -> curio.canEquip(slot)).orElse(true));
    }

    @Override
    public boolean canUnequip(ItemStack stack, SlotContext slot, LivingEntity entity) {
        return contents(stack).stream().allMatch(accessory -> CuriosApi.getCurio(accessory)
                .map(curio -> curio.canUnequip(slot)).orElse(true));
    }

    @Override
    public void onEquip(ItemStack stack, SlotContext slot, LivingEntity wearer) {
        forEachCurio(stack, slot, (curio, context) -> curio.onEquip(context, ItemStack.EMPTY));
    }

    @Override
    public void onUnequip(ItemStack stack, SlotContext slot, LivingEntity wearer) {
        forEachCurio(stack, slot, (curio, context) -> curio.onUnequip(context, ItemStack.EMPTY));
    }

    @Override
    public void tick(ItemStack stack, SlotContext slot, LivingEntity wearer) {
        forEachCurio(stack, slot, top.theillusivec4.curios.api.type.capability.ICurio::curioTick);
    }

    private static void forEachCurio(ItemStack stack, SlotContext slot,
            java.util.function.BiConsumer<top.theillusivec4.curios.api.type.capability.ICurio, SlotContext> action) {
        var accessories = contents(stack);
        for (int i = 0; i < accessories.size(); i++) {
            var accessory = accessories.get(i).copy();
            CuriosApi.getCurio(accessory).ifPresent(curio -> action.accept(curio, slot));
            replaceIfChanged(stack, i, accessory, slot.entity());
        }
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(ItemStack stack, SlotContext slot, LivingEntity wearer, Identifier id) {
        var modifiers = super.getModifiers(stack, slot, wearer, id);
        for (var accessory : contents(stack)) {
            top.theillusivec4.curios.api.type.capability.ICurioItem.forEachModifier(accessory, slot, modifiers::put);
        }
        return modifiers;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext tooltipContext, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltips, TooltipFlag tooltipType) {
        var subStacks = contents(stack);

        var innerTooltipData = new ArrayList<Component>();

        for (int i = 0; i < subStacks.size(); i++) {
            var subStack = subStacks.get(i);

            var subTooltip = subStacks.get(i).getTooltipLines(tooltipContext,null, tooltipType);

            for (int j = 0; j < subTooltip.size(); j++) {
                if (j == 0) {
                    var text = new TooltipComponentText(new AgglomerationTooltipData(Component.literal(getSelectedIndex(stack) == i ? "> " : "• "), subStack, subTooltip.get(j)));

                    innerTooltipData.add(text);
                } else {
                    innerTooltipData.add(Component.literal("  ").append(subTooltip.get(j)));
                }
            }
        }

        for (var subStack : subStacks) {
            if (!subStack.isEmpty()) continue;
            innerTooltipData.add(Component.empty());
            innerTooltipData.add(Component.translatable("item.things.consolation_cake.hint"));
        }

        innerTooltipData.forEach(tooltips);
    }

    public static final class Renderer implements ICurioRenderer {
        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
                ItemStack stack, SlotContext reference, PoseStack matrices, SubmitNodeCollector collector,
                int light, S renderState, RenderLayerParent<S, M> parent,
                EntityRendererProvider.Context context, float headYaw, float headPitch) {
            if (!Things.CONFIG.renderTrinkets() || !Things.CONFIG.renderAgglomerationTrinket()) return;
            for (var accessory : contents(stack)) {
                var renderer = ICurioRenderer.getOrNull(accessory);
                if (renderer == null) continue;
                matrices.pushPose();
                renderer.render(accessory, reference, matrices, collector, light, renderState, parent, context, headYaw, headPitch);
                matrices.popPose();
            }
        }
    }

    //--

    public record ScrollHandStackTrinket(boolean mainHandStack) implements CustomPacketPayload {
        public static final Type<ScrollHandStackTrinket> TYPE = ThingsNetwork.type("scroll_held_agglomeration");
        public static final StreamCodec<FriendlyByteBuf, ScrollHandStackTrinket> CODEC = StreamCodec.of(
                (buffer, packet) -> buffer.writeBoolean(packet.mainHandStack()), buffer -> new ScrollHandStackTrinket(buffer.readBoolean()));
        @Override public Type<ScrollHandStackTrinket> type() { return TYPE; }

        public static void scrollItemStack(ScrollHandStackTrinket message, ServerPlayer player){
            var stack = message.mainHandStack ? player.getMainHandItem() : player.getOffhandItem();

            if (!stack.is(ThingsItems.AGGLOMERATION)) return;
            var accessories = contents(stack);
            if (accessories.size() < 2) return;

            AgglomerationItem.scrollSelectedStack(stack);

            player.sendOverlayMessage(Component.literal("> ")
                    .append(accessories.get(getSelectedIndex(stack)).getHoverName()));
        }
    }

    public record ScrollStackFromSlotTrinket(boolean fromPlayerInv, int slotId) implements CustomPacketPayload {
        public static final Type<ScrollStackFromSlotTrinket> TYPE = ThingsNetwork.type("scroll_inventory_agglomeration");
        public static final StreamCodec<FriendlyByteBuf, ScrollStackFromSlotTrinket> CODEC = StreamCodec.of((buffer, packet) -> {
            buffer.writeBoolean(packet.fromPlayerInv());
            buffer.writeVarInt(packet.slotId());
        }, buffer -> new ScrollStackFromSlotTrinket(buffer.readBoolean(), buffer.readVarInt()));

        @Override public Type<ScrollStackFromSlotTrinket> type() { return TYPE; }

        public static void scrollItemStack(ScrollStackFromSlotTrinket message, ServerPlayer player){
            if (!Things.CONFIG.enableAgglomerationInvScrollSelection()
                    || (message.fromPlayerInv && !player.getAbilities().instabuild)) return;
            int limit = message.fromPlayerInv ? 9 : player.containerMenu.slots.size();
            if (message.slotId < 0 || message.slotId >= limit) return;
            var slot = message.fromPlayerInv ? null : player.containerMenu.getSlot(message.slotId);
            var inventory = player.getInventory();
            var stack = slot == null ? inventory.getItem(message.slotId) : slot.getItem();

            if (!stack.is(ThingsItems.AGGLOMERATION) || !stack.has(CONTENTS)) return;

            AgglomerationItem.scrollSelectedStack(stack);
            if (slot == null || slot.container == inventory) {
                int inventoryIndex = slot == null ? message.slotId : slot.getContainerSlot();
                inventory.setChanged();
                player.connection.send(new ClientboundSetPlayerInventoryPacket(inventoryIndex, stack.copy()));
            } else {
                slot.setChanged();
            }
            player.containerMenu.broadcastChanges();
        }
    }

    public record SelectedStackComponent(int index) {
        public static final SelectedStackComponent DEFAULT = new SelectedStackComponent(0);

        private static final Codec<SelectedStackComponent> CODEC = Codec.INT.fieldOf("index").codec()
                .xmap(SelectedStackComponent::new, SelectedStackComponent::index);

        public static final DataComponentType<SelectedStackComponent> COMPONENT_TYPE = DataComponentType.<SelectedStackComponent>builder()
                .persistent(CODEC)
                .networkSynchronized(ByteBufCodecs.VAR_INT.map(SelectedStackComponent::new, SelectedStackComponent::index))
                .cacheEncoding()
                .build();
    }
}
