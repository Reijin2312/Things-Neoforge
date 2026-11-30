package com.glisco.things.misc;

import com.glisco.things.Things;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public record GleamingOreModifier(Holder<PlacedFeature> feature) implements BiomeModifier {
    public static final MapCodec<GleamingOreModifier> CODEC = PlacedFeature.CODEC.fieldOf("feature")
            .xmap(GleamingOreModifier::new, GleamingOreModifier::feature);

    @Override
    public void modify(net.minecraft.core.RegistryAccess registries, Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && Things.CONFIG.generateGleamingOre() && biome.is(BiomeTags.IS_OVERWORLD)) {
            builder.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, feature);
        }
    }

    @Override
    public MapCodec<GleamingOreModifier> codec() {
        return CODEC;
    }
}
