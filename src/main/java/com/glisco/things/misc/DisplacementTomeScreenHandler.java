package com.glisco.things.misc;

import com.glisco.things.Things;
import com.glisco.things.ThingsNetwork;
import com.glisco.things.items.ThingsItems;
import com.glisco.things.items.generic.DisplacementTomeItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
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
            int currentFuel = book.getOrCreateTag().contains("Fuel") ? book.getOrCreateTag().getInt("Fuel") : 0;

            if (currentFuel < Things.CONFIG.displacementTomeFuelConsumption()) {
                serverPlayer.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 0);
                return;
            }

            CompoundTag bookTargetsTag = book.getOrCreateTagElement("Targets");
            if (!bookTargetsTag.contains(location)) return;

            DisplacementTomeItem.Target target = DisplacementTomeItem.Target.get(bookTargetsTag, location);
            if (!target.teleportPlayer(serverPlayer)) return;
            book.getOrCreateTag().putInt("Fuel", currentFuel - Things.CONFIG.displacementTomeFuelConsumption());
            serverPlayer.level().playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.MASTER, 1, 1);
            serverPlayer.closeContainer();
        } else {
            ThingsNetwork.sendToServer(ActionPacket.teleport(location));
        }
    }

    public void addPoint(String name) {
        if (this.player instanceof ServerPlayer player) {
            var targets = book.getOrCreateTagElement("Targets");
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(ThingsItems.DISPLACEMENT_PAGE));
            if (slot < 0 || name.isBlank() || name.length() > 64 || name.indexOf(':') >= 0
                    || targets.contains(name) || targets.size() >= 8) return;
            var pages = player.getInventory().getItem(slot);
            pages.shrink(1);
            player.getInventory().setChanged();
            player.connection.send(new ClientboundContainerSetSlotPacket(ClientboundContainerSetSlotPacket.PLAYER_INVENTORY, 0, slot, pages.copy()));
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

    public record UpdateClientPacket(ItemStack tome) {}

    public record ActionPacket(Action action, String data) {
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
