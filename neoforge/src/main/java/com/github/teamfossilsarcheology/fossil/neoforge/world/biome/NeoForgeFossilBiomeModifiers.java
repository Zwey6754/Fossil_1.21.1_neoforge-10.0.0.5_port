package com.github.teamfossilsarcheology.fossil.neoforge.world.biome;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.world.feature.placement.ModPlacedFeatures;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers.AddFeaturesBiomeModifier;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class NeoForgeFossilBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_MOAI_STATUE = createKey("add_moai_statue");

    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        feature(ADD_MOAI_STATUE, ModPlacedFeatures.MOAI_STATUE_KEY, Biomes.BEACH, GenerationStep.Decoration.SURFACE_STRUCTURES, context);
    }

    private static void feature(ResourceKey<BiomeModifier> key, ResourceKey<PlacedFeature> feature, ResourceKey<Biome> biome, GenerationStep.Decoration generationStep, BootstrapContext<BiomeModifier> context) {
        context.register(key, new AddFeaturesBiomeModifier(HolderSet.direct(context.lookup(Registries.BIOME).getOrThrow(biome)),
                HolderSet.direct(context.lookup(Registries.PLACED_FEATURE).getOrThrow(feature)), generationStep));
    }

    private static ResourceKey<BiomeModifier> createKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, FossilMod.location(name));
    }
}
