package com.glisco.things;

import com.glisco.things.blocks.PlacedItemBlockEntity;
import com.glisco.things.blocks.ThingsBlocks;
import com.glisco.things.client.ThingsClient;
import com.glisco.things.compat.curios.ThingsEquipment;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.trinkets.AgglomerationItem;
import com.glisco.things.items.trinkets.SocksItem;
import com.glisco.things.misc.DisplacementTomeScreenHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ThingsNetwork {
    private ThingsNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        var network = event.registrar("1");

        network.playToServer(OpenEnderChestPacket.TYPE, StreamCodec.unit(new OpenEnderChestPacket()), (packet, context) -> openEnderPouch((ServerPlayer) context.player()));
        network.playToServer(PlaceItemPacket.TYPE, PlaceItemPacket.CODEC,
                (packet, context) -> placeItem(packet.target(), (ServerPlayer) context.player()));
        network.playToServer(ToggleSocksJumpBoostPacket.TYPE, StreamCodec.unit(new ToggleSocksJumpBoostPacket()),
                (packet, context) -> toggleSocks((ServerPlayer) context.player()));
        network.playToServer(DisplacementTomeScreenHandler.ActionPacket.TYPE, DisplacementTomeScreenHandler.ActionPacket.CODEC,
                (packet, context) -> {
                    var player = (ServerPlayer) context.player();
                    if (!(player.containerMenu instanceof DisplacementTomeScreenHandler menu) || !menu.stillValid(player)) return;
                    switch (packet.action()) {
                        case TELEPORT -> menu.requestTeleport(packet.data());
                        case CREATE_POINT -> menu.addPoint(packet.data());
                        case DELETE_POINT -> menu.deletePoint(packet.data());
                        case RENAME_POINT -> menu.renamePoint(packet.data());
                    }
                });
        network.playToServer(AgglomerationItem.ScrollHandStackTrinket.TYPE, AgglomerationItem.ScrollHandStackTrinket.CODEC,
                (packet, context) -> AgglomerationItem.ScrollHandStackTrinket.scrollItemStack(packet, (ServerPlayer) context.player()));
        network.playToServer(AgglomerationItem.ScrollStackFromSlotTrinket.TYPE, AgglomerationItem.ScrollStackFromSlotTrinket.CODEC,
                (packet, context) -> AgglomerationItem.ScrollStackFromSlotTrinket.scrollItemStack(packet, (ServerPlayer) context.player()));
        network.playToClient(DisplacementTomeScreenHandler.UpdateClientPacket.TYPE, DisplacementTomeScreenHandler.UpdateClientPacket.CODEC,
                (packet, context) -> ThingsClient.updateTome(packet.tome()));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) {
        return new CustomPacketPayload.Type<>(Things.id(id));
    }

    private static void toggleSocks(ServerPlayer player) {
        ThingsEquipment.find(player, ThingsItems.SOCKS).ifPresent(stack -> {
            var enabled = stack.get(SocksItem.JUMPY_AND_ENABLED);
            if (enabled == null) return;
            stack.set(SocksItem.JUMPY_AND_ENABLED, !enabled);
            var world = player.level();
            world.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_IN, SoundSource.PLAYERS, 1, 2);
            world.sendParticles(ParticleTypes.WAX_OFF, player.getX(), player.getY() + 1,
                    player.getZ(), 25, 0.5, 1, 0.5, 0);
        });
    }

    private static void placeItem(BlockHitResult hit, ServerPlayer player) {
        var world = player.level();
        var support = hit.getBlockPos();
        var pos = support.relative(hit.getDirection());
        if (!player.isWithinBlockInteractionRange(support, 0) || !world.hasChunkAt(support) || !world.hasChunkAt(pos)
                || !world.isInWorldBounds(pos) || !world.getBlockState(pos).isAir()
                || !world.mayInteract(player, support) || !world.mayInteract(player, pos)
                || !world.getBlockState(support).isFaceSturdy(world, support, hit.getDirection())) return;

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

    public record OpenEnderChestPacket() implements CustomPacketPayload {
        public static final Type<OpenEnderChestPacket> TYPE = ThingsNetwork.type("open_ender_chest");
        @Override public Type<OpenEnderChestPacket> type() { return TYPE; }
    }

    public record PlaceItemPacket(BlockHitResult target) implements CustomPacketPayload {
        public static final Type<PlaceItemPacket> TYPE = ThingsNetwork.type("place_item");
        public static final StreamCodec<RegistryFriendlyByteBuf, PlaceItemPacket> CODEC = StreamCodec.of(
                (buffer, packet) -> buffer.writeBlockHitResult(packet.target()), buffer -> new PlaceItemPacket(buffer.readBlockHitResult()));
        @Override public Type<PlaceItemPacket> type() { return TYPE; }
    }

    public record ToggleSocksJumpBoostPacket() implements CustomPacketPayload {
        public static final Type<ToggleSocksJumpBoostPacket> TYPE = ThingsNetwork.type("toggle_socks_jump_boost");
        @Override public Type<ToggleSocksJumpBoostPacket> type() { return TYPE; }
    }

    public static void openEnderPouch(net.minecraft.server.level.ServerPlayer player) {
        if (ThingsEquipment.equipped(player, ThingsItems.ENDER_POUCH)) {
            player.openMenu(new SimpleMenuProvider((id, inventory, owner) ->
                    ChestMenu.threeRows(id, inventory, owner.getEnderChestInventory()),
                    Component.translatable("container.enderpouch")));
        }
    }
}
