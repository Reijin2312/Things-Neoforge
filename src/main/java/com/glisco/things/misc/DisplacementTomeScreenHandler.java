package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import net.minecraft.network.protocol.game.ClientboundSetPlayerInventoryPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;

public class DisplacementTomeScreenHandler extends AbstractContainerMenu {

    private ItemStack book;
    private final Player player;

    public DisplacementTomeScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, ItemStack.EMPTY);
    }

    public DisplacementTomeScreenHandler(int syncId, Inventory playerInventory, ItemStack book) {
        super(Things.DISPLACEMENT_TOME_SCREEN_HANDLER, syncId);
        this.book = book;
        this.player = playerInventory.player;
    }

    @Override
    public void addSlotListener(ContainerListener listener) {
        super.addSlotListener(listener);
    }

    @Override
    public boolean stillValid(Player player) {
        return !book.isEmpty() && (player.getItemInHand(InteractionHand.MAIN_HAND) == book
                || player.getItemInHand(InteractionHand.OFF_HAND) == book);
    }

    public void setBook(ItemStack book) {
        this.book = book;
    }

    public void requestTeleport(String location) {
        if (this.player instanceof ServerPlayer serverPlayer) {
            int currentFuel = book.get(DisplacementTomeItem.FUEL);

            if (currentFuel < Things.CONFIG.displacementTomeFuelConsumption()) {
                serverPlayer.playSound(SoundEvents.ENDERMAN_TELEPORT, 1, 0);
                return;
            }

            var targets = book.get(DisplacementTomeItem.TARGETS);
            var target = targets.get(location);
            if (target == null || !target.teleportPlayer(serverPlayer)) return;

            currentFuel -= Things.CONFIG.displacementTomeFuelConsumption();
            book.set(DisplacementTomeItem.FUEL, currentFuel);
            serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.MASTER, 1, 1);
            serverPlayer.closeContainer();
        } else {
            ThingsNetwork.sendToServer(ActionPacket.teleport(location));
        }
    }

    public void addPoint(String name) {
        if (this.player instanceof ServerPlayer player) {
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ThingsItems.DISPLACEMENT_PAGE));
            if (slot < 0 || !DisplacementTomeItem.isValidTargetName(name)
                    || book.get(DisplacementTomeItem.TARGETS).containsKey(name)
                    || book.get(DisplacementTomeItem.TARGETS).size() >= 8) {
                return;
            }
            var pages = player.getInventory().getItem(slot);
            pages.shrink(1);
            player.getInventory().setChanged();
            player.connection.send(new ClientboundSetPlayerInventoryPacket(slot, pages.copy()));
            DisplacementTomeItem.storeTeleportTargetInBook(book,
                    DisplacementTomeItem.Target.fromPlayer(player), name, false);
            updateClient();
        } else {
            ThingsNetwork.sendToServer(ActionPacket.create(name));
        }
    }

    public boolean deletePoint(String name) {
        if (this.player instanceof ServerPlayer) {
            boolean result = DisplacementTomeItem.deletePoint(book, name);
            updateClient();
            return result;
        } else {
            ThingsNetwork.sendToServer(ActionPacket.delete(name));
            return true;
        }
    }

    public boolean renamePoint(String data) {
        if (this.player instanceof ServerPlayer) {
            boolean result = DisplacementTomeItem.rename(book, data);
            updateClient();
            return result;
        } else {
            ThingsNetwork.sendToServer(ActionPacket.rename(data));
            return true;
        }
    }

    private void updateClient() {
        ThingsNetwork.sendToPlayer((ServerPlayer) this.player, new UpdateClientPacket(book));
    }

    public ItemStack getBook() {
        return book;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer)) {
            player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1, 1);
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public record UpdateClientPacket(ItemStack tome) implements CustomPacketPayload {
        public static final Type<UpdateClientPacket> TYPE = ThingsNetwork.type("update_displacement_tome");
        public static final StreamCodec<RegistryFriendlyByteBuf, UpdateClientPacket> CODEC = ItemStack.OPTIONAL_STREAM_CODEC
                .map(UpdateClientPacket::new, UpdateClientPacket::tome);

        @Override public Type<UpdateClientPacket> type() { return TYPE; }
    }

    public record ActionPacket(Action action, String data) implements CustomPacketPayload {
        public static final Type<ActionPacket> TYPE = ThingsNetwork.type("displacement_tome_action");
        public static final StreamCodec<FriendlyByteBuf, ActionPacket> CODEC = StreamCodec.of((buffer, packet) -> {
            buffer.writeEnum(packet.action());
            buffer.writeUtf(packet.data(), 129);
        }, buffer -> new ActionPacket(buffer.readEnum(Action.class), buffer.readUtf(129)));

        @Override public Type<ActionPacket> type() { return TYPE; }

        public enum Action {TELEPORT, DELETE_POINT, RENAME_POINT, CREATE_POINT}

        public static ActionPacket teleport(String where) {
            return new ActionPacket(Action.TELEPORT, where);
        }

        public static ActionPacket create(String what) {
            return new ActionPacket(Action.CREATE_POINT, what);
        }

        public static ActionPacket rename(String which) {
            return new ActionPacket(Action.RENAME_POINT, which);
        }

        public static ActionPacket delete(String which) {
            return new ActionPacket(Action.DELETE_POINT, which);
        }
    }
}
