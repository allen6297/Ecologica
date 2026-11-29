package com.allen6297.ecologica.block;

import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.allen6297.ecologica.tag.EcologicaTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 * Moss that follows rock the lichen has already broken. It sits on gravel, sand, and coarse dirt.
 * Intact stone is not its home. On coarse dirt, a small patch can give way to a stunted shrub.
 */
public class TundraMossBlock extends CarpetBlock {
    public static final int SPREAD_ODDS = 4;
    public static final int SHRUB_ODDS = 6;
    /** Moss in the 3×3, including this one, before dirt can grow a shrub. */
    public static final int MIN_PATCH = 2;

    public TundraMossBlock(BlockBehaviour.@NonNull Properties properties) {
        super(properties);
    }

    public static boolean isInvited(@NonNull LevelReader level, @NonNull BlockPos pos) {
        return level.getBiome(pos).is(EcologicaTags.Biomes.HAS_SPROUTED_LICHEN);
    }

    public static boolean canSitOn(@NonNull LevelReader level, @NonNull BlockPos pos) {
        return level.getBlockState(pos.below()).is(EcologicaTags.Blocks.TUNDRA_MOSS_SUPPORTS);
    }

    public static boolean trySpread(@NonNull LevelAccessor level, @NonNull BlockPos origin, @NonNull BlockPos target) {
        if (!isInvited(level, origin)) {
            return false;
        }
        int dx = Math.abs(target.getX() - origin.getX());
        int dz = Math.abs(target.getZ() - origin.getZ());
        if (target.getY() != origin.getY() || dx + dz != 1) {
            return false;
        }
        if (!level.getBlockState(target).isAir() || !canSitOn(level, target)) {
            return false;
        }
        level.setBlock(target, EcologicaBlocks.TUNDRA_MOSS.get().defaultBlockState(), 3);
        return true;
    }

    public static int mossNearby(@NonNull LevelReader level, @NonNull BlockPos pos) {
        int found = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (level.getBlockState(pos.offset(dx, 0, dz)).is(EcologicaBlocks.TUNDRA_MOSS.get())) {
                    found++;
                }
            }
        }
        return found;
    }

    /** Coarse dirt, and a second moss nearby. Gravel and sand are still too young for a shrub. */
    public static boolean readyForShrub(@NonNull LevelReader level, @NonNull BlockPos pos) {
        return level.getBlockState(pos).is(EcologicaBlocks.TUNDRA_MOSS.get())
                && level.getBlockState(pos.below()).is(Blocks.COARSE_DIRT)
                && mossNearby(level, pos) >= MIN_PATCH;
    }

    public static boolean tryBecomeShrub(@NonNull LevelAccessor level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!isInvited(level, pos) || !readyForShrub(level, pos)) {
            return false;
        }
        BlockState shrub = random.nextBoolean()
                ? EcologicaBlocks.ORANGE_STUNTED_SHRUB.get().defaultBlockState()
                : EcologicaBlocks.YELLOW_STUNTED_SHRUB.get().defaultBlockState();
        level.setBlock(pos, shrub, 3);
        return true;
    }

    @Override
    protected boolean canSurvive(@NonNull BlockState state, @NonNull LevelReader level, @NonNull BlockPos pos) {
        return canSitOn(level, pos);
    }

    @Override
    protected @NonNull BlockState updateShape(
            @NonNull BlockState state,
            @NonNull LevelReader level,
            @NonNull ScheduledTickAccess ticks,
            @NonNull BlockPos pos,
            @NonNull Direction direction,
            @NonNull BlockPos neighborPos,
            @NonNull BlockState neighbor,
            @NonNull RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            if (level instanceof Level concrete && !concrete.isClientSide()) {
                Block.popResource(concrete, pos, new ItemStack(this));
            }
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
    }

    @Override
    protected void randomTick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!isInvited(level, pos)) {
            return;
        }
        if (random.nextInt(SPREAD_ODDS) == 0) {
            Direction face = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            trySpread(level, pos, pos.relative(face));
        }
        if (random.nextInt(SHRUB_ODDS) == 0) {
            tryBecomeShrub(level, pos, random);
        }
    }
}
