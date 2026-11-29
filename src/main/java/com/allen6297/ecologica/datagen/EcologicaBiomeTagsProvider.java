package com.allen6297.ecologica.datagen;

import com.allen6297.ecologica.Ecologica;
import com.allen6297.ecologica.tag.EcologicaTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.world.level.biome.Biomes;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class EcologicaBiomeTagsProvider extends BiomeTagsProvider {
    public EcologicaBiomeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Ecologica.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        tag(EcologicaTags.Biomes.HAS_BOG_IRON).add(Biomes.SWAMP, Biomes.MANGROVE_SWAMP);
        tag(EcologicaTags.Biomes.HAS_GREENSTONE).add(Biomes.SNOWY_PLAINS);
        tag(EcologicaTags.Biomes.HAS_SPROUTED_LICHEN).add(Biomes.SNOWY_PLAINS);
        tag(EcologicaTags.Biomes.HAS_MUSKOX).add(Biomes.SNOWY_PLAINS);
        tag(EcologicaTags.Biomes.HAS_LICHEN_WOODLAND).add(Biomes.SNOWY_TAIGA);
    }
}