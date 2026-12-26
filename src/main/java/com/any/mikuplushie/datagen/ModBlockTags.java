package com.any.mikuplushie.datagen;

import com.any.mikuplushie.registry.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

import java.util.concurrent.CompletableFuture;

public class ModBlockTags extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }

    private static ResourceKey<Block> key(Block block) {
        return ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(block));
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        builder(BlockTags.CROPS).add(key(ModBlocks.LEEK_CROP)).setReplace(false);
        builder(BlockTags.MAINTAINS_FARMLAND).add(key(ModBlocks.LEEK_CROP)).setReplace(false);
    }
}
