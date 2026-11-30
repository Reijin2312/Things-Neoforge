package com.glisco.things;

import com.glisco.things.blocks.PlacedItemBlockEntity;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import com.glisco.things.misc.LegacyItemData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.BiConsumer;
import java.util.function.Function;

public final class ThingsNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            Things.id("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    public static void init() {
        serverbound(0, OpenEnderChestPacket.class, (packet, buffer) -> {}, buffer -> new OpenEnderChestPacket(),
                (packet, player) -> openEnderPouch(player));
        serverbound(1, PlaceItemPacket.class, (packet, buffer) -> buffer.writeBlockHitResult(packet.target()),
                buffer -> new PlaceItemPacket(buffer.readBlockHitResult()), ThingsNetwork::placeItem);
        serverbound(2, ToggleSocksJumpBoostPacket.class, (packet, buffer) -> {}, buffer -> new ToggleSocksJumpBoostPacket(),
                (packet, player) -> ThingsEquipment.find(player, ThingsItems.SOCKS).ifPresent(stack -> {
                    if (!LegacyItemData.getBoolean(stack, SocksItem.JUMPY_KEY)) return;
                    String key = SocksItem.JUMP_BOOST_TOGGLE_KEY;
                    LegacyItemData.put(stack, key, !LegacyItemData.getBoolean(stack, key));
                    player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_IN, SoundSource.PLAYERS, 1, 2);
                    player.serverLevel().sendParticles(ParticleTypes.WAX_OFF, player.getX(), player.getY() + 1,
                            player.getZ(), 25, 0.5, 1.0, 0.5, 0);
                }));
        serverbound(3, DisplacementTomeScreenHandler.ActionPacket.class,
                (packet, buffer) -> { buffer.writeEnum(packet.action()); buffer.writeUtf(packet.data(), 129); },
                buffer -> new DisplacementTomeScreenHandler.ActionPacket(
                        buffer.readEnum(DisplacementTomeScreenHandler.ActionPacket.Action.class), buffer.readUtf(129)),
                (packet, player) -> {
                    if (!(player.containerMenu instanceof DisplacementTomeScreenHandler menu) || !menu.stillValid(player)) return;
                    switch (packet.action()) {
                        case TELEPORT -> menu.requestTeleport(packet.data());
                        case CREATE_POINT -> menu.addPoint(packet.data());
                        case DELETE_POINT -> menu.deletePoint(packet.data());
                        case RENAME_POINT -> menu.renamePoint(packet.data());
                    }
                });
        serverbound(4, AgglomerationItem.ScrollHandStackTrinket.class,
                (packet, buffer) -> buffer.writeBoolean(packet.mainHandStack()),
                buffer -> new AgglomerationItem.ScrollHandStackTrinket(buffer.readBoolean()),
                AgglomerationItem.ScrollHandStackTrinket::scrollItemStack);
        serverbound(5, AgglomerationItem.ScrollStackFromSlotTrinket.class,
                (packet, buffer) -> { buffer.writeBoolean(packet.fromPlayerInv()); buffer.writeVarInt(packet.slotId()); },
                buffer -> new AgglomerationItem.ScrollStackFromSlotTrinket(buffer.readBoolean(), buffer.readVarInt()),
                AgglomerationItem.ScrollStackFromSlotTrinket::scrollItemStack);
        CHANNEL.messageBuilder(DisplacementTomeScreenHandler.UpdateClientPacket.class, 6, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((packet, buffer) -> buffer.writeItem(packet.tome()))
                .decoder(buffer -> new DisplacementTomeScreenHandler.UpdateClientPacket(buffer.readItem()))
                .consumerMainThread((packet, context) -> {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ThingsClient.updateTome(packet.tome()));
                    context.get().setPacketHandled(true);
                }).add();
    }

    private static <T> void serverbound(int discriminator, Class<T> type, BiConsumer<T, FriendlyByteBuf> encode,
                                        Function<FriendlyByteBuf, T> decode, BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.messageBuilder(type, discriminator, NetworkDirection.PLAY_TO_SERVER)
                .encoder(encode).decoder(decode)
                .consumerMainThread((T packet, java.util.function.Supplier<NetworkEvent.Context> supplier) -> {
                    NetworkEvent.Context context = supplier.get();
                    if (context.getSender() != null) handler.accept(packet, context.getSender());
                    context.setPacketHandled(true);
                }).add();
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    private static void placeItem(PlaceItemPacket packet, ServerPlayer player) {
        BlockHitResult hit = packet.target();
        var world = player.serverLevel();
        var support = hit.getBlockPos();
        var pos = support.relative(hit.getDirection());
        if (!player.canReach(support, 0) || !world.hasChunkAt(support) || !world.hasChunkAt(pos)
                || !world.isInWorldBounds(pos) || !world.getBlockState(pos).isAir()
                || !world.mayInteract(player, support) || !world.mayInteract(player, pos)
                || !world.getBlockState(support).isFaceSturdy(world, support, hit.getDirection())) {
            return;
        }

        var stack = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (stack.isEmpty()) return;
        if (world.setBlockAndUpdate(pos, ThingsBlocks.PLACED_ITEM.defaultBlockState()
                .setValue(BlockStateProperties.FACING, hit.getDirection().getOpposite()))
                && world.getBlockEntity(pos) instanceof PlacedItemBlockEntity placed) {
            placed.setItem(stack.copyWithCount(1));
            placed.setChanged();
            if (!player.getAbilities().instabuild) stack.shrink(1);
        }
    }

    public record OpenEnderChestPacket() {}
    public record PlaceItemPacket(BlockHitResult target) {}
    public record ToggleSocksJumpBoostPacket() {}

    public static void openEnderPouch(net.minecraft.server.level.ServerPlayer player) {
        if (ThingsEquipment.equipped(player, ThingsItems.ENDER_POUCH)) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                    ChestMenu.threeRows(id, inventory, owner.getEnderChestInventory()),
                    Component.translatable("container.enderpouch")));
        }
    }
}
