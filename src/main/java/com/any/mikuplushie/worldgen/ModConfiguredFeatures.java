package com.any.mikuplushie.worldgen;

import com.any.mikuplushie.MikuPlushie;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Since 26.3 configured features are just called features (registry "worldgen/feature").
 * The features are generated as JSON by {@link com.any.mikuplushie.datagen.ModWorldGenerator}.
 */
public class ModConfiguredFeatures {

    //FEATURE KEYS
    public static final ResourceKey<Feature> LEEK_KEY = registerKey("leek");

    public static ResourceKey<Feature> registerKey (String name) {
        return ResourceKey.create(Registries.FEATURE, MikuPlushie.id(name));
    }
}
