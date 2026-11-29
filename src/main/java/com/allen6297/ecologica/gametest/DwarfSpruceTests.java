package com.allen6297.ecologica.gametest;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.block.DwarfSpruce;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A spruce sapling in the lichen woodland grows a short vanilla spruce, not a custom log.
 */
public class DwarfSpruceTests {
    public static void placeBuildsAShortTrunk(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(3, 2, 3);
        helper.setBlock(origin.below(), Blocks.DIRT);
        for (int y = 0; y < 5; y++) {
            helper.setBlock(origin.above(y), Blocks.AIR);
        }
        DwarfSpruce.place(helper.getLevel(), helper.absolutePos(origin));
        helper.assertBlockPresent(Blocks.SPRUCE_LOG, origin);
        helper.assertBlockPresent(Blocks.SPRUCE_LOG, origin.above(DwarfSpruce.TRUNK_HEIGHT - 1));
        helper.assertBlockPresent(Blocks.SPRUCE_LEAVES, origin.above(DwarfSpruce.TRUNK_HEIGHT));
        helper.succeed();
    }

    public static void growthFollowsTheWoodlandTag(@NonNull GameTestHelper helper) {
        BlockPos sapling = new BlockPos(3, 2, 3);
        BlockState stage = Blocks.SPRUCE_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 1);
        helper.setBlock(sapling.below(), Blocks.DIRT);
        helper.getLevel().setBlock(helper.absolutePos(sapling), stage, 3);
        boolean grew = DwarfSpruce.tryReplaceGrowth(helper.getLevel(), helper.absolutePos(sapling), stage);
        boolean invited = DwarfSpruce.isWoodland(helper.getLevel(), helper.absolutePos(sapling));
        if (invited && !grew) {
            helper.fail("a staged spruce sapling in a lichen woodland should become a dwarf tree");
        }
        if (!invited && grew) {
            helper.fail("outside the woodland tag a spruce sapling should stay a vanilla spruce");
        }
        helper.succeed();
    }

    public static void firstStageDoesNotSkipTheSapling(@NonNull GameTestHelper helper) {
        BlockPos sapling = new BlockPos(3, 2, 3);
        BlockState young = Blocks.SPRUCE_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 0);
        helper.getLevel().setBlock(helper.absolutePos(sapling), young, 3);
        if (DwarfSpruce.tryReplaceGrowth(helper.getLevel(), helper.absolutePos(sapling), young)) {
            helper.fail("the first growth stage should only age the sapling, even in a woodland");
        }
        helper.succeed();
    }

    public static void trunkIsExactlyThreeVanillaSpruceLogs(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(2, 2, 2);
        helper.setBlock(origin.below(), Blocks.DIRT);
        for (int y = 0; y < 6; y++) {
            helper.setBlock(origin.above(y), Blocks.AIR);
        }
        DwarfSpruce.place(helper.getLevel(), helper.absolutePos(origin));
        for (int y = 0; y < DwarfSpruce.TRUNK_HEIGHT; y++) {
            helper.assertBlockPresent(Blocks.SPRUCE_LOG, origin.above(y));
        }
        helper.assertBlockPresent(Blocks.SPRUCE_LEAVES, origin.above(DwarfSpruce.TRUNK_HEIGHT));
        helper.assertBlockPresent(Blocks.SPRUCE_LEAVES, origin.above(DwarfSpruce.TRUNK_HEIGHT - 1).north());
        helper.assertBlockPresent(Blocks.AIR, origin.above(DwarfSpruce.TRUNK_HEIGHT + 1));
        helper.succeed();
    }
}
