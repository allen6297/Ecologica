package com.allen6297.ecologica.gametest;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.block.TundraMossBlock;
import com.allen6297.ecologica.registry.EcologicaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;

/**
 * Moss follows broken rock. A shrub only appears once that rock is coarse dirt and the moss has company.
 */
public class SuccessionTests {
    public static void mossRefusesIntactStone(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.STONE);
        helper.setBlock(moss, EcologicaBlocks.TUNDRA_MOSS.get());
        if (TundraMossBlock.canSitOn(helper.getLevel(), helper.absolutePos(moss))) {
            helper.fail("tundra moss should not hold onto intact stone");
        }
        helper.succeed();
    }

    public static void mossSitsOnGravel(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.GRAVEL);
        if (!TundraMossBlock.canSitOn(helper.getLevel(), helper.absolutePos(moss.below().above()))) {
            helper.fail("gravel is broken rock, so moss should sit on it");
        }
        helper.succeed();
    }

    public static void spreadFollowsTheTundraTag(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(3, 2, 3);
        BlockPos target = origin.east();
        helper.setBlock(origin.below(), Blocks.GRAVEL);
        helper.setBlock(target.below(), Blocks.SAND);
        helper.setBlock(origin, EcologicaBlocks.TUNDRA_MOSS.get());
        helper.setBlock(target, Blocks.AIR);
        ServerLevel level = helper.getLevel();
        boolean spread = TundraMossBlock.trySpread(level, helper.absolutePos(origin), helper.absolutePos(target));
        boolean invited = TundraMossBlock.isInvited(level, helper.absolutePos(origin));
        if (invited && !spread) {
            helper.fail("tundra moss should spread onto nearby broken rock inside an invited biome");
        }
        if (!invited && spread) {
            helper.fail("tundra moss should not colonize a biome that has not been invited");
        }
        helper.succeed();
    }

    public static void spreadRefusesStone(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(3, 2, 3);
        BlockPos target = origin.east();
        helper.setBlock(origin.below(), Blocks.GRAVEL);
        helper.setBlock(target.below(), Blocks.DEEPSLATE);
        helper.setBlock(origin, EcologicaBlocks.TUNDRA_MOSS.get());
        if (TundraMossBlock.trySpread(helper.getLevel(), helper.absolutePos(origin), helper.absolutePos(target))) {
            helper.fail("moss should not spread onto intact deepslate");
        }
        helper.succeed();
    }

    public static void dirtPatchCanBecomeAShrub(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.COARSE_DIRT);
        helper.setBlock(moss.east().below(), Blocks.COARSE_DIRT);
        helper.setBlock(moss, EcologicaBlocks.TUNDRA_MOSS.get());
        helper.setBlock(moss.east(), EcologicaBlocks.TUNDRA_MOSS.get());
        if (!TundraMossBlock.readyForShrub(helper.getLevel(), helper.absolutePos(moss))) {
            helper.fail("two moss on coarse dirt should be ready to give way to a shrub");
        }
        helper.succeed();
    }

    public static void gravelDoesNotBecomeAShrub(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.GRAVEL);
        helper.setBlock(moss.east().below(), Blocks.GRAVEL);
        helper.setBlock(moss, EcologicaBlocks.TUNDRA_MOSS.get());
        helper.setBlock(moss.east(), EcologicaBlocks.TUNDRA_MOSS.get());
        if (TundraMossBlock.readyForShrub(helper.getLevel(), helper.absolutePos(moss))) {
            helper.fail("gravel is not soil yet, so the shrub should wait");
        }
        helper.succeed();
    }

    public static void loneMossOnDirtStaysMoss(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.COARSE_DIRT);
        helper.setBlock(moss, EcologicaBlocks.TUNDRA_MOSS.get());
        if (TundraMossBlock.readyForShrub(helper.getLevel(), helper.absolutePos(moss))) {
            helper.fail("a single moss should not turn into a shrub");
        }
        helper.succeed();
    }

    public static void shrubReplaceFollowsTheTag(@NonNull GameTestHelper helper) {
        BlockPos moss = new BlockPos(3, 2, 3);
        helper.setBlock(moss.below(), Blocks.COARSE_DIRT);
        helper.setBlock(moss.east().below(), Blocks.COARSE_DIRT);
        helper.setBlock(moss, EcologicaBlocks.TUNDRA_MOSS.get());
        helper.setBlock(moss.east(), EcologicaBlocks.TUNDRA_MOSS.get());
        ServerLevel level = helper.getLevel();
        boolean became = TundraMossBlock.tryBecomeShrub(level, helper.absolutePos(moss), RandomSource.create(1));
        boolean invited = TundraMossBlock.isInvited(level, helper.absolutePos(moss));
        if (invited && !became) {
            helper.fail("an invited coarse-dirt patch should grow a stunted shrub");
        }
        if (!invited && became) {
            helper.fail("a shrub should not replace moss outside the tundra tag");
        }
        helper.succeed();
    }
}
