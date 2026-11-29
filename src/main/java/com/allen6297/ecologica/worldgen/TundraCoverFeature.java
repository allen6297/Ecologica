package com.allen6297.ecologica.worldgen;

import com.allen6297.ecologica.block.TundraMossBlock;
import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jspecify.annotations.NonNull;

/**
 * Moss on broken rock, or a shrub only where that rock has already become coarse dirt.
 */
public record TundraCoverFeature(boolean shrub) implements Feature {
    public static final MapCodec<TundraCoverFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.BOOL.fieldOf("shrub").forGetter(TundraCoverFeature::shrub)
    ).apply(instance, TundraCoverFeature::new));

    @Override
    public @NonNull MapCodec<TundraCoverFeature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(@NonNull WorldGenLevel level, @NonNull ChunkGenerator chunkGenerator, @NonNull RandomSource random, @NonNull BlockPos origin) {
        BlockPos ground = origin;
        if (!level.getBlockState(origin).isFaceSturdy(level, origin, Direction.UP)) {
            ground = origin.below();
        }
        BlockPos at = ground.above();
        BlockState occupied = level.getBlockState(at);
        if (!occupied.isAir() && !occupied.canBeReplaced()) {
            return false;
        }
        if (this.shrub) {
            if (!level.getBlockState(ground).is(Blocks.COARSE_DIRT)) {
                return false;
            }
            BlockState shrub = random.nextBoolean()
                    ? EcologicaBlocks.ORANGE_STUNTED_SHRUB.get().defaultBlockState()
                    : EcologicaBlocks.YELLOW_STUNTED_SHRUB.get().defaultBlockState();
            level.setBlock(at, shrub, 2);
            return true;
        }
        if (!TundraMossBlock.canSitOn(level, at)) {
            return false;
        }
        level.setBlock(at, EcologicaBlocks.TUNDRA_MOSS.get().defaultBlockState(), 2);
        return true;
    }
}
