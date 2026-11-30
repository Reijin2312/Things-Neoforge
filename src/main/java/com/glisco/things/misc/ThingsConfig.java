package com.glisco.things.misc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Files;

public final class ThingsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private boolean generateGleamingOre = true;
    private boolean appleTrinket = true;
    private float waxGlandMultiplier = 10f;
    private int infernalScepterDurability = 64;
    private boolean nerfBeaconsWithMomentum = true;
    private boolean renderTrinkets = true;
    private boolean renderAppleTrinket = true;
    private boolean renderAgglomerationTrinket = true;
    private boolean makeLockedContainersUnbreakable = false;
    private boolean enableAgglomeration = true;
    private boolean enableAgglomerationInvScrollSelection = true;
    private int displacementTomeFuelConsumption = 1;
    private boolean enableRecallPotionRecipe = true;
    private String recallPotionIngredient = "minecraft:ender_pearl";
    private float sockPerLevelSpeedAmplifier = .02f;

    public EffectLevels effectLevels = new EffectLevels();

    private static java.nio.file.Path configFile() {
        return FMLPaths.CONFIGDIR.get().resolve("things.json5");
    }

    public static com.google.gson.JsonObject readOptions() {
        return GSON.toJsonTree(createAndLoad()).getAsJsonObject();
    }

    public static void saveOptions(com.google.gson.JsonObject options) throws IOException {
        var file = configFile();
        Files.createDirectories(file.getParent());
        var temporary = Files.createTempFile(file.getParent(), "things-", ".json5");
        try {
            Files.writeString(temporary, GSON.toJson(options) + System.lineSeparator());
            try {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    public static ThingsConfig createAndLoad() {
        var file = configFile();
        try {
            if (Files.exists(file)) {
                try (var reader = Files.newBufferedReader(file)) {
                    var config = GSON.fromJson(reader, ThingsConfig.class);
                    if (config != null) {
                        if (config.effectLevels == null) config.effectLevels = new EffectLevels();
                        return config;
                    }
                }
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, GSON.toJson(new ThingsConfig()) + System.lineSeparator());
            }
        } catch (IOException | JsonParseException exception) {
            LogUtils.getLogger().warn("Could not read Things config {}", file, exception);
        }
        return new ThingsConfig();
    }

    public boolean generateGleamingOre() { return generateGleamingOre; }
    public boolean appleTrinket() { return appleTrinket; }
    public float waxGlandMultiplier() { return waxGlandMultiplier; }
    public int infernalScepterDurability() { return infernalScepterDurability; }
    public boolean nerfBeaconsWithMomentum() { return nerfBeaconsWithMomentum; }
    public boolean renderTrinkets() { return renderTrinkets; }
    public boolean renderAppleTrinket() { return renderAppleTrinket; }
    public boolean renderAgglomerationTrinket() { return renderAgglomerationTrinket; }
    public boolean makeLockedContainersUnbreakable() { return makeLockedContainersUnbreakable; }
    public boolean enableAgglomeration() { return enableAgglomeration; }
    public boolean enableAgglomerationInvScrollSelection() { return enableAgglomerationInvScrollSelection; }
    public int displacementTomeFuelConsumption() { return Math.max(1, Math.min(128, displacementTomeFuelConsumption)); }
    public boolean enableRecallPotionRecipe() { return enableRecallPotionRecipe; }
    public Identifier recallPotionIngredient() { return Identifier.parse(recallPotionIngredient); }
    public float sockPerLevelSpeedAmplifier() { return sockPerLevelSpeedAmplifier; }

    public static final class EffectLevels {
        private int mossNecklaceRegen = 2;
        private int miningGloveMomentum = 2;
        private int riotGauntletStrength = 1;

        public int mossNecklaceRegen() { return Math.max(1, Math.min(16, mossNecklaceRegen)); }
        public int miningGloveMomentum() { return Math.max(1, Math.min(16, miningGloveMomentum)); }
        public int riotGauntletStrength() { return Math.max(1, Math.min(16, riotGauntletStrength)); }
    }
}
