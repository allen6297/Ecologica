package com.allen6297.ecologica.gametest;

import org.jspecify.annotations.NonNull;

import com.allen6297.ecologica.block.SproutedGlowLichenBlock;
import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.allen6297.ecologica.worldgen.GreenstoneBeltFeature;
import com.allen6297.ecologica.worldgen.TundraColumnFeature;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;

/**
 * The tundra column, the greenstone belt, and the lichen that eats the rock.
 */
public class TundraTests {
    public static void columnTurnsSoilAndStoneIntoDeepslate(@NonNull GameTestHelper helper) {
        BlockPos grass = new BlockPos(1, 1, 1);
        helper.setBlock(grass, Blocks.GRASS_BLOCK);
        helper.setBlock(grass.above(), Blocks.DIRT);
        helper.setBlock(grass.above(2), Blocks.STONE);
        BlockPos bottom = helper.absolutePos(grass);
        TundraColumnFeature.rewrite(helper.getLevel(), bottom, bottom.getY(), bottom.getY() + 2);
        helper.assertBlockPresent(Blocks.DEEPSLATE, grass);
        helper.assertBlockPresent(Blocks.DEEPSLATE, grass.above());
        helper.assertBlockPresent(Blocks.DEEPSLATE, grass.above(2));
        helper.succeed();
    }

    public static void columnLeavesWaterAndWood(@NonNull GameTestHelper helper) {
        BlockPos water = new BlockPos(2, 1, 1);
        helper.setBlock(water, Blocks.WATER);
        helper.setBlock(water.above(), Blocks.OAK_LOG);
        BlockPos bottom = helper.absolutePos(water);
        TundraColumnFeature.rewrite(helper.getLevel(), bottom, bottom.getY(), bottom.getY() + 1);
        helper.assertBlockPresent(Blocks.WATER, water);
        helper.assertBlockPresent(Blocks.OAK_LOG, water.above());
        helper.succeed();
    }

    public static void beltSetsGreenstoneOreAndAVein(@NonNull GameTestHelper helper) {
        for (int x = 0; x <= 6; x++) {
            for (int z = 0; z <= 6; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.DEEPSLATE);
            }
        }
        BlockPos center = new BlockPos(3, 1, 3);
        helper.setBlock(center.below(), Blocks.DEEPSLATE);
        GreenstoneBeltFeature.placeBelt(helper.getLevel(), helper.absolutePos(center));
        helper.assertBlockPresent(EcologicaBlocks.SMOOTH_BASALT_IRON_ORE.get(), center);
        helper.assertBlockPresent(Blocks.RAW_IRON_BLOCK, center.east());
        helper.assertBlockPresent(Blocks.SMOOTH_BASALT, center.north());
        helper.assertBlockPresent(EcologicaBlocks.SMOOTH_BASALT_IRON_ORE.get(), center.below());
        helper.succeed();
    }

    public static void stoneWeathersToGravel(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        if (!SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create())) {
            helper.fail("stone under sprouted lichen should weather");
        }
        helper.assertBlockPresent(Blocks.GRAVEL, lichen.below());
        helper.succeed();
    }

    public static void gravelWeathersToSand(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.GRAVEL);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create());
        helper.assertBlockPresent(Blocks.SAND, lichen.below());
        helper.succeed();
    }

    public static void sandWeathersToSoil(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.SAND);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create());
        helper.assertBlockPresent(Blocks.COARSE_DIRT, lichen.below());
        helper.succeed();
    }

    public static void coarseDirtFinishesTheLichen(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.COARSE_DIRT);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create());
        helper.assertBlockPresent(Blocks.COARSE_DIRT, lichen.below());
        BlockState left = helper.getBlockState(lichen);
        if (left.is(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get())) {
            helper.fail("finished lichen should clear or leave vegetation, not stay sprouted");
        }
        if (!left.isAir() && !left.is(EcologicaBlocks.TUNDRA_MOSS.get())) {
            helper.fail("finish pool should pick air or tundra moss");
        }
        helper.succeed();
    }

    public static void mudDoesNotWeather(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.MUD);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        if (SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create())) {
            helper.fail("mud is not the lichen's substrate");
        }
        helper.assertBlockPresent(Blocks.MUD, lichen.below());
        helper.succeed();
    }

    public static void shearsHaltWeathering(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        SproutedGlowLichenBlock.shear(helper.getLevel(), helper.absolutePos(lichen));
        helper.assertBlockPresent(EcologicaBlocks.SHEARED_GLOW_LICHEN.get(), lichen);
        if (SproutedGlowLichenBlock.tryWeather(helper.getLevel(), helper.absolutePos(lichen), RandomSource.create())) {
            helper.fail("sheared lichen should leave the stone alone");
        }
        helper.assertBlockPresent(Blocks.STONE, lichen.below());
        helper.succeed();
    }

    public static void shadeHaltsWeathering(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        helper.setBlock(lichen, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        helper.setBlock(lichen.above(), Blocks.STONE);
        if (SproutedGlowLichenBlock.seesSun(helper.getLevel(), helper.absolutePos(lichen))) {
            helper.fail("a block overhead should keep the lichen from working");
        }
        helper.setBlock(lichen.above(), Blocks.AIR);
        if (!SproutedGlowLichenBlock.seesSun(helper.getLevel(), helper.absolutePos(lichen))) {
            helper.fail("open sky should let the lichen work");
        }
        helper.succeed();
    }

    public static void sproutedSpreadsOntoAnAdjacentFace(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(2, 2, 2);
        BlockPos adjacent = origin.south();
        helper.setBlock(origin.below(), Blocks.STONE);
        helper.setBlock(adjacent.below(), Blocks.STONE);
        helper.setBlock(origin, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        helper.setBlock(adjacent, Blocks.AIR);
        if (!SproutedGlowLichenBlock.spreadFromFace(helper.getLevel(), helper.absolutePos(origin), Direction.DOWN, Direction.SOUTH)) {
            helper.fail("sprouted lichen should grow a face onto the next rock");
        }
        helper.assertBlockPresent(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get(), adjacent);
        if (!MultifaceBlock.hasFace(helper.getBlockState(adjacent), Direction.DOWN)) {
            helper.fail("the new lichen should hold the floor, the same way the parent does");
        }
        helper.assertBlockPresent(Blocks.AIR, adjacent.south());
        helper.succeed();
    }

    public static void shearedLichenDoesNotSpread(@NonNull GameTestHelper helper) {
        BlockPos origin = new BlockPos(2, 2, 2);
        helper.setBlock(origin.below(), Blocks.STONE);
        helper.setBlock(origin.south().below(), Blocks.STONE);
        helper.setBlock(origin, SproutedGlowLichenBlock.withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get()));
        SproutedGlowLichenBlock.shear(helper.getLevel(), helper.absolutePos(origin));
        if (SproutedGlowLichenBlock.spreadFromFace(helper.getLevel(), helper.absolutePos(origin), Direction.DOWN, Direction.SOUTH)) {
            helper.fail("sheared lichen stays where it was cut");
        }
        helper.assertBlockPresent(Blocks.AIR, origin.south());
        if (SproutedGlowLichenBlock.roll(new FixedInt(0), SproutedGlowLichenBlock.SPREAD_ODDS)) {
            // A zero roll is a hit. Sheared lichen never reaches this roll because it does not tick,
            // and spreadFromFace already refused it.
        } else {
            helper.fail("a zero from the random source should be the tick that spreads");
        }
        if (SproutedGlowLichenBlock.roll(new FixedInt(1), SproutedGlowLichenBlock.SPREAD_ODDS)) {
            helper.fail("any other roll should wait");
        }
        helper.succeed();
    }

    public static void glowLichenBecomesSproutedAndKeepsItsFaces(@NonNull GameTestHelper helper) {
        helper.setBiome(Biomes.SNOWY_PLAINS);
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        helper.setBlock(lichen.north(), Blocks.STONE);
        BlockState glow = Blocks.GLOW_LICHEN.defaultBlockState()
                .setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true)
                .setValue(MultifaceBlock.getFaceProperty(Direction.NORTH), true);
        helper.setBlock(lichen, glow);
        if (!SproutedGlowLichenBlock.tryConvert(helper.getLevel(), helper.absolutePos(lichen), glow)) {
            helper.fail("ordinary glow lichen in sunlight and an invited biome should sprout");
        }
        BlockState sprouted = helper.getBlockState(lichen);
        if (!sprouted.is(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get())
                || !MultifaceBlock.hasFace(sprouted, Direction.DOWN)
                || !MultifaceBlock.hasFace(sprouted, Direction.NORTH)
                || MultifaceBlock.hasFace(sprouted, Direction.UP)) {
            helper.fail("sprouting should keep the faces the glow lichen already had");
        }
        if (SproutedGlowLichenBlock.roll(new FixedInt(1), SproutedGlowLichenBlock.CONVERT_ODDS)) {
            helper.fail("conversion should miss when the roll is not zero");
        }
        helper.succeed();
    }

    public static void glowLichenStaysOrdinaryOutsideTheBiomeOrTheSun(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        BlockState glow = Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.DOWN), true);
        helper.setBiome(Biomes.PLAINS);
        helper.setBlock(lichen, glow);
        if (SproutedGlowLichenBlock.tryConvert(helper.getLevel(), helper.absolutePos(lichen), glow)) {
            helper.fail("glow lichen outside the sprouted-lichen biomes should stay ordinary");
        }
        helper.setBiome(Biomes.SNOWY_PLAINS);
        helper.setBlock(lichen.above(), Blocks.STONE);
        if (SproutedGlowLichenBlock.tryConvert(helper.getLevel(), helper.absolutePos(lichen), glow)) {
            helper.fail("shade should keep ordinary glow lichen from sprouting");
        }
        helper.assertBlockPresent(Blocks.GLOW_LICHEN, lichen);
        helper.succeed();
    }

    public static void bonemealSproutsGlowLichen(@NonNull GameTestHelper helper) {
        BlockPos lichen = new BlockPos(3, 2, 3);
        helper.setBlock(lichen.below(), Blocks.STONE);
        helper.setBlock(lichen, Blocks.GLOW_LICHEN);
        SproutedGlowLichenBlock.onBonemeal(new net.neoforged.neoforge.event.entity.player.BonemealEvent(
                null,
                helper.getLevel(),
                helper.absolutePos(lichen),
                helper.getBlockState(lichen),
                net.minecraft.world.level.block.BonemealSource.INTERACTION,
                net.minecraft.world.item.Items.BONE_MEAL.getDefaultInstance()));
        helper.assertBlockPresent(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get(), lichen);
        if (!MultifaceBlock.hasFace(helper.getBlockState(lichen), Direction.DOWN)) {
            helper.fail("bonemeal on a floor lichen should leave it holding that floor");
        }
        helper.succeed();
    }

    /** nextInt always returns this value, so a spread or conversion roll can be forced. */
    private static final class FixedInt implements RandomSource {
        private final int value;

        private FixedInt(int value) {
            this.value = value;
        }

        @Override
        public int nextInt() {
            return this.value;
        }

        @Override
        public int nextInt(int bound) {
            return Math.floorMod(this.value, bound);
        }

        @Override
        public long nextLong() {
            return this.value;
        }

        @Override
        public boolean nextBoolean() {
            return this.value == 0;
        }

        @Override
        public float nextFloat() {
            return 0.0F;
        }

        @Override
        public double nextDouble() {
            return 0.0;
        }

        @Override
        public double nextGaussian() {
            return 0.0;
        }

        @Override
        public void setSeed(long seed) {
        }

        @Override
        public RandomSource fork() {
            return this;
        }

        @Override
        public PositionalRandomFactory forkPositional() {
            throw new UnsupportedOperationException();
        }
    }
}
