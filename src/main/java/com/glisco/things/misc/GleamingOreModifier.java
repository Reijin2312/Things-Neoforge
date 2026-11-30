package com.glisco.things.misc;

import com.glisco.things.Things;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

public record GleamingOreModifier(Holder<PlacedFeature> feature) implements BiomeModifier {
    public static final Codec<GleamingOreModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PlacedFeature.CODEC.fieldOf("feature").forGetter(GleamingOreModifier::feature)
    ).apply(instance, GleamingOreModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.ADD && Things.CONFIG.generateGleamingOre() && biome.is(BiomeTags.IS_OVERWORLD)) {
            builder.getGenerationSettings().addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, feature);
        }
    }

    @Override
    public Codec<GleamingOreModifier> codec() {
        return CODEC;
    }
}
