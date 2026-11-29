package com.allen6297.ecologica.worldgen;

import com.allen6297.ecologica.block.DwarfSpruce;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.jspecify.annotations.NonNull;

/** A few short spruces where the woodland tag has invited the tree line. */
public record DwarfSpruceFeature() implements Feature {
    public static final MapCodec<DwarfSpruceFeature> CODEC = MapCodec.unit(DwarfSpruceFeature::new);

    @Override
    public @NonNull MapCodec<DwarfSpruceFeature> codec() {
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
        if (!ground.equals(origin) && !level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) {
            return false;
        }
        DwarfSpruce.place(level, at);
        return true;
    }
}
