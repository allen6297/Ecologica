package com.allen6297.ecologica.gametest;

import com.allen6297.ecologica.block.DwarfSpruce;
import com.allen6297.ecologica.block.DwarfSpruceLogBlock;
import com.allen6297.ecologica.registry.EcologicaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A spruce sapling in the lichen woodland grows a short trunk, and an axe strips that trunk.
 */
public class DwarfSpruceTests {
    public static void placeBuildsAShortTrunk(GameTestHelper helper) {
        BlockPos origin = new BlockPos(3, 2, 3);
        helper.setBlock(origin.below(), Blocks.DIRT);
        for (int y = 0; y < 5; y++) {
            helper.setBlock(origin.above(y), Blocks.AIR);
        }
        DwarfSpruce.place(helper.getLevel(), helper.absolutePos(origin));
        helper.assertBlockPresent(EcologicaBlocks.DWARF_SPRUCE_LOG.get(), origin);
        helper.assertBlockPresent(EcologicaBlocks.DWARF_SPRUCE_LOG.get(), origin.above(DwarfSpruce.TRUNK_HEIGHT - 1));
        helper.assertBlockPresent(Blocks.SPRUCE_LEAVES, origin.above(DwarfSpruce.TRUNK_HEIGHT));
        helper.succeed();
    }

    public static void growthFollowsTheWoodlandTag(GameTestHelper helper) {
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

    public static void firstStageDoesNotSkipTheSapling(GameTestHelper helper) {
        BlockPos sapling = new BlockPos(3, 2, 3);
        BlockState young = Blocks.SPRUCE_SAPLING.defaultBlockState().setValue(SaplingBlock.STAGE, 0);
        helper.getLevel().setBlock(helper.absolutePos(sapling), young, 3);
        if (DwarfSpruce.tryReplaceGrowth(helper.getLevel(), helper.absolutePos(sapling), young)) {
            helper.fail("the first growth stage should only age the sapling, even in a woodland");
        }
        helper.succeed();
    }

    public static void axeStripsTheLog(GameTestHelper helper) {
        BlockPos log = new BlockPos(3, 2, 3);
        helper.setBlock(log, EcologicaBlocks.DWARF_SPRUCE_LOG.get());
        DwarfSpruceLogBlock.strip(helper.getLevel(), helper.absolutePos(log));
        helper.assertBlockPresent(EcologicaBlocks.STRIPPED_DWARF_SPRUCE_LOG.get(), log);
        helper.succeed();
    }
}
