package com.glisco.things.misc;

import com.glisco.things.Things;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

public class SockDataComponent implements net.neoforged.neoforge.common.util.ValueIOSerializable {

    private final Player bearer;

    public boolean jumpySocksEquipped = false;

    private float speedModification = 0;
    private final Int2IntMap sockSpeeds = new Int2IntOpenHashMap();

    public SockDataComponent(Player bearer) {
        this.bearer = bearer;
    }

    public void updateSockSpeed(int slot, int speed) {
        if (this.sockSpeeds.get(slot) == speed) return;

        this.modifySpeed(-Things.CONFIG.sockPerLevelSpeedAmplifier() * this.sockSpeeds.get(slot));

        this.sockSpeeds.put(slot, speed);
        this.modifySpeed(Things.CONFIG.sockPerLevelSpeedAmplifier() * speed);
    }

    public void modifySpeed(float amount) {
        if (amount == 0) return;

        float cleanWalkSpeed = bearer.getAbilities().getWalkingSpeed() - speedModification;
        speedModification += amount;
        if (speedModification < 0) speedModification = 0;

        final var modifiedSpeed = cleanWalkSpeed + speedModification;

        bearer.getAbilities().setWalkingSpeed(modifiedSpeed);
        bearer.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(modifiedSpeed);
        bearer.onUpdateAbilities();
    }

    public void setModifier(float target) {
        modifySpeed(target - speedModification);
    }

    public void clearSockSpeed(int slot) {
        this.sockSpeeds.remove(slot);
    }

    @Override
    public void deserialize(net.minecraft.world.level.storage.ValueInput input) {
        speedModification = input.getFloatOr("SpeedModification", 0);
        sockSpeeds.clear();
        for (var speed : input.childrenListOrEmpty("SockSpeeds")) {
            sockSpeeds.put(speed.getIntOr("Slot", 0), speed.getIntOr("Speed", 0));
        }
    }

    @Override
    public void serialize(net.minecraft.world.level.storage.ValueOutput output) {
        output.putFloat("SpeedModification", speedModification);
        var speeds = output.childrenList("SockSpeeds");
        sockSpeeds.forEach((slot, speed) -> {
            var entry = speeds.addChild();
            entry.putInt("Slot", slot);
            entry.putInt("Speed", speed);
        });
    }
}
