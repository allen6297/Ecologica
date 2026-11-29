package com.allen6297.ecologica.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

/**
 * The short orange or yellow shrub that follows tundra soil. It only holds on coarse dirt,
 * which is the last step of the lichen's weathering.
 */
public class StuntedShrubBlock extends VegetationBlock {
    public StuntedShrubBlock(BlockBehaviour.@NonNull Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(@NonNull BlockState state, net.minecraft.world.level.@NonNull BlockGetter level, @NonNull BlockPos pos) {
        //This should be a tag not hardcoded!
        return state.is(Blocks.COARSE_DIRT);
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
}
