package com.allen6297.ecologica.block;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.tag.EcologicaTags;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A spruce sapling that grows inside the lichen woodland becomes a short tree of vanilla spruce logs.
 * The second growth stage is the one that would have placed a full spruce.
 */
public final class DwarfSpruce {
    public static final int TRUNK_HEIGHT = 3;

    private DwarfSpruce() {}

    public static boolean isWoodland(@NonNull LevelReader level, @NonNull BlockPos pos) {
        return level.getBiome(pos).is(EcologicaTags.Biomes.HAS_LICHEN_WOODLAND);
    }

    /**
     * @return true when this growth should not also run the vanilla tree
     */
    public static boolean tryReplaceGrowth(@NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull BlockState state) {
        if (!state.is(Blocks.SPRUCE_SAPLING) || state.getValue(SaplingBlock.STAGE) == 0 || !isWoodland(level, pos)) {
            return false;
        }
        place(level, pos);
        return true;
    }

    public static void place(@NonNull LevelAccessor level, @NonNull BlockPos origin) {
        for (int y = 0; y < TRUNK_HEIGHT; y++) {
            BlockPos trunk = origin.above(y);
            BlockState there = level.getBlockState(trunk);
            if (y == 0 || there.isAir() || there.canBeReplaced()) {
                level.setBlock(trunk, Blocks.SPRUCE_LOG.defaultBlockState(), 3);
            }
        }
        BlockPos crown = origin.above(TRUNK_HEIGHT - 1);
        BlockPos[] leaves = {
                crown.above(),
                crown.north(),
                crown.south(),
                crown.east(),
                crown.west()
        };
        for (BlockPos leaf : leaves) {
            BlockState there = level.getBlockState(leaf);
            if (there.isAir() || there.canBeReplaced()) {
                level.setBlock(leaf, Blocks.SPRUCE_LEAVES.defaultBlockState(), 3);
            }
        }
    }
}
