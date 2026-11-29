package com.allen6297.ecologica.block;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.allen6297.ecologica.Ecologica;
import com.allen6297.ecologica.registry.EcologicaBlocks;
import com.allen6297.ecologica.registry.EcologicaDatapacks;
import com.allen6297.ecologica.tag.EcologicaTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;

/**
 * Glow lichen that has been fed. It keeps the faces of the vanilla lichen it replaces.
 * In sunlight it weathers the rock it holds onto, and it spreads its own faces onto adjacent
 * supports the way vanilla glow lichen does. Shears pause it. Mud is a seat, not food.
 *
 * <p>Spread is not limited to {@code ecologica:has_sprouted_lichen}. Placing this block outside
 * those biomes is the player's choice, and it still works. Ordinary glow lichen only becomes
 * this block inside that tag, and only in sunlight, so a muskox herd can still graze the mat
 * before it sprouts.
 */
public class SproutedGlowLichenBlock extends MultifaceSpreadeableBlock {
    /**
     * One in this many random ticks weathers one attached block.
     * A block is ticked about every 68 seconds, so this is a few times per Minecraft day.
     */
    public static final int WEATHER_ODDS = 4;
    /**
     * One in this many random ticks tries to add one adjacent sprouted face.
     * About three attempts per Minecraft day, which shows up within a few days on open rock.
     */
    public static final int SPREAD_ODDS = 6;
    /**
     * One in this many random ticks, ordinary glow lichen in an invited biome becomes sprouted.
     * About once per Minecraft day per block. Slow enough that grazing still matters.
     */
    public static final int CONVERT_ODDS = 20;

    private final boolean active;
    private final MultifaceSpreader spreader;

    public SproutedGlowLichenBlock(BlockBehaviour.@NonNull Properties properties, boolean active) {
        super(properties);
        this.active = active;
        this.spreader = new MultifaceSpreader(new SupportConfig(this));
    }

    public static @NonNull BlockState withDownFace(@NonNull Block block) {
        return block.defaultBlockState().setValue(getFaceProperty(Direction.DOWN), true);
    }

    /** Copies every face from a glow-lichen-like state onto {@code block}. Faces the target lacks are skipped. */
    public static @NonNull BlockState copyFaces(@NonNull BlockState from, @NonNull Block block) {
        BlockState to = block.defaultBlockState();
        for (Direction direction : Direction.values()) {
            if (hasFace(from, direction) && to.hasProperty(getFaceProperty(direction))) {
                to = to.setValue(getFaceProperty(direction), true);
            }
        }
        return to;
    }

    public static boolean roll(@NonNull RandomSource random, int odds) {
        return odds > 0 && random.nextInt(odds) == 0;
    }

    public static void onBonemeal(@NonNull BonemealEvent event) {
        if (!event.getState().is(Blocks.GLOW_LICHEN)) {
            return;
        }
        BlockState sprouted = copyFaces(event.getState(), EcologicaBlocks.SPROUTED_GLOW_LICHEN.get());
        if (!hasAnyFace(sprouted)) {
            if (!canSitOn(event.getLevel(), event.getPos())) {
                return;
            }
            sprouted = withDownFace(EcologicaBlocks.SPROUTED_GLOW_LICHEN.get());
        } else if (!sprouted.canSurvive(event.getLevel(), event.getPos())) {
            return;
        }
        event.setCanceled(true);
        event.setSuccessful(true);
        if (event.getLevel() instanceof ServerLevel server) {
            server.setBlock(event.getPos(), sprouted, 3);
        }
    }

    public static boolean canSitOn(@NonNull LevelReader level, @NonNull BlockPos pos) {
        return level.getBlockState(pos.below()).is(EcologicaTags.Blocks.LICHEN_SUPPORTS);
    }

    /**
     * The next block in the weathering chain, or null when this block is not eaten.
     * Mud is deliberately null: a fen's mud is not the lichen's substrate.
     */
    public static @Nullable Block weathered(@NonNull BlockState state) {
        if (state.is(Blocks.STONE)
                || state.is(Blocks.DEEPSLATE)
                || state.is(Blocks.SMOOTH_BASALT)
                || state.is(Blocks.COBBLESTONE)
                || state.is(Blocks.TUFF)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE)) {
            return Blocks.GRAVEL;
        }
        if (state.is(Blocks.GRAVEL)) {
            return Blocks.SAND;
        }
        if (state.is(Blocks.SAND)) {
            return Blocks.COARSE_DIRT;
        }
        return null;
    }

    /**
     * Coarse dirt is the end of the chain. The lichen's job is done: pick from the datapack pool
     * {@link EcologicaDatapacks#DEFAULT_FINISH}. No item drop.
     * <p>Vegetation pools are reloadable registries, so they live on the server reloadables,
     * not {@link LevelAccessor#registryAccess()} (same as cooking fuels).
     */
    public static void finish(@NonNull LevelAccessor level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        BlockState replacement = server.getServer().reloadableRegistries().lookup()
                .lookup(EcologicaDatapacks.VEGETATION_POOLS)
                .flatMap(registry -> registry.get(EcologicaDatapacks.DEFAULT_FINISH))
                .map(Holder.Reference::value)
                .map(pool -> pool.pick(random))
                .orElseGet(() -> {
                    Ecologica.LOGGER.warn("Missing vegetation pool {}", EcologicaDatapacks.DEFAULT_FINISH.identifier());
                    return Blocks.AIR.defaultBlockState();
                });
        if (!replacement.isAir() && !replacement.canSurvive(level, pos)) {
            replacement = Blocks.AIR.defaultBlockState();
        }
        level.setBlock(pos, replacement, 3);
    }

    public static boolean openToSky(@NonNull LevelReader level, @NonNull BlockPos pos) {
        // canSeeSky reads a heightmap that a freshly placed block has not updated yet.
        BlockPos.MutableBlockPos above = pos.mutable();
        for (int y = pos.getY() + 1; y < level.getMaxY(); y++) {
            above.setY(y);
            if (level.getBlockState(above).canOcclude()) {
                return false;
            }
        }
        return true;
    }

    public static boolean seesSun(@NonNull LevelReader level, @NonNull BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof SproutedGlowLichenBlock lichen) || !lichen.active) {
            return false;
        }
        return openToSky(level, pos);
    }

    public static boolean tryWeather(@NonNull LevelAccessor level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof SproutedGlowLichenBlock lichen) || !lichen.active) {
            return false;
        }
        for (Direction direction : Direction.values()) {
            if (!hasFace(state, direction)) {
                continue;
            }
            BlockPos support = pos.relative(direction);
            BlockState under = level.getBlockState(support);
            if (under.is(Blocks.COARSE_DIRT)) {
                finish(level, pos, random);
                return true;
            }
            Block next = weathered(under);
            if (next == null) {
                continue;
            }
            level.setBlock(support, next.defaultBlockState(), 3);
            if (next == Blocks.COARSE_DIRT) {
                finish(level, pos, random);
            }
            return true;
        }
        return false;
    }

    /**
     * Grows one sprouted face from {@code fromFace} toward {@code spreadDirection}.
     * Same rules as vanilla glow lichen: another face here, the same face one block over, or a wrap onto the far side.
     */
    public static boolean spreadFromFace(
            @NonNull LevelAccessor level, @NonNull BlockPos origin, @NonNull Direction fromFace, @NonNull Direction spreadDirection) {
        BlockState state = level.getBlockState(origin);
        if (!(state.getBlock() instanceof SproutedGlowLichenBlock lichen) || !lichen.active) {
            return false;
        }
        return lichen.spreader.spreadFromFaceTowardDirection(state, level, origin, fromFace, spreadDirection, false).isPresent();
    }

    public static void trySpread(@NonNull LevelAccessor level, @NonNull BlockPos origin, @NonNull RandomSource random) {
        BlockState state = level.getBlockState(origin);
        if (!(state.getBlock() instanceof SproutedGlowLichenBlock lichen) || !lichen.active) {
            return;
        }
        lichen.spreader.spreadFromRandomFaceTowardRandomDirection(state, level, origin, random);
    }

    public static void shear(@NonNull LevelAccessor level, @NonNull BlockPos pos) {
        BlockState sheared = copyFaces(level.getBlockState(pos), EcologicaBlocks.SHEARED_GLOW_LICHEN.get());
        if (!hasAnyFace(sheared)) {
            sheared = withDownFace(EcologicaBlocks.SHEARED_GLOW_LICHEN.get());
        }
        level.setBlock(pos, sheared, 3);
    }

    /**
     * Ordinary glow lichen, in an invited biome and in sunlight, becomes sprouted and keeps its faces.
     * The random-tick odds live in {@link #onVanillaRandomTick}; this helper always tries.
     */
    public static boolean tryConvert(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state) {
        if (!state.is(Blocks.GLOW_LICHEN) || !level.getBiome(pos).is(EcologicaTags.Biomes.HAS_SPROUTED_LICHEN) || !openToSky(level, pos)) {
            return false;
        }
        BlockState sprouted = copyFaces(state, EcologicaBlocks.SPROUTED_GLOW_LICHEN.get());
        if (!hasAnyFace(sprouted) || !sprouted.canSurvive(level, pos)) {
            return false;
        }
        if (level instanceof LevelAccessor writable) {
            writable.setBlock(pos, sprouted, 3);
        }
        return true;
    }

    public static void onVanillaRandomTick(
            @NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!roll(random, CONVERT_ODDS)) {
            return;
        }
        tryConvert(level, pos, state);
    }

    @Override
    public @NonNull MultifaceSpreader getSpreader() {
        return this.spreader;
    }

    @Override
    protected boolean canSurvive(@NonNull BlockState state, @NonNull LevelReader level, @NonNull BlockPos pos) {
        boolean any = false;
        for (Direction direction : Direction.values()) {
            if (!hasFace(state, direction)) {
                continue;
            }
            BlockPos support = pos.relative(direction);
            if (!level.getBlockState(support).is(EcologicaTags.Blocks.LICHEN_SUPPORTS) || !canAttachTo(level, pos, direction)) {
                return false;
            }
            any = true;
        }
        return any;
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
        BlockState updated = super.updateShape(state, level, ticks, pos, direction, neighborPos, neighbor, random);
        if (!updated.isAir()) {
            for (Direction face : Direction.values()) {
                if (!hasFace(updated, face)) {
                    continue;
                }
                BlockPos support = pos.relative(face);
                if (!level.getBlockState(support).is(EcologicaTags.Blocks.LICHEN_SUPPORTS)) {
                    updated = updated.setValue(getFaceProperty(face), false);
                }
            }
        }
        if (updated.isAir() || !hasAnyFace(updated)) {
            if (hasAnyFace(state) && level instanceof Level concrete && !concrete.isClientSide()) {
                Block.popResource(concrete, pos, new ItemStack(this));
            }
            return Blocks.AIR.defaultBlockState();
        }
        return updated;
    }

    @Override
    protected void randomTick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!seesSun(level, pos)) {
            return;
        }
        if (roll(random, WEATHER_ODDS)) {
            tryWeather(level, pos, random);
        }
        if (roll(random, SPREAD_ODDS)) {
            trySpread(level, pos, random);
        }
    }

    @Override
    protected @NonNull InteractionResult useItemOn(
            @NonNull ItemStack stack,
            @NonNull BlockState state,
            @NonNull Level level,
            @NonNull BlockPos pos,
            @NonNull Player player,
            @NonNull InteractionHand hand,
            @NonNull BlockHitResult hit) {
        if (!this.active || !stack.is(Items.SHEARS)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            shear(level, pos);
            stack.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Vanilla's spreader will cling to any full face. This one only accepts lichen supports,
     * and a sheared lichen refuses every destination.
     */
    private static final class SupportConfig extends MultifaceSpreader.DefaultSpreaderConfig {
        private final SproutedGlowLichenBlock lichen;

        private SupportConfig(SproutedGlowLichenBlock lichen) {
            super(lichen);
            this.lichen = lichen;
        }

        @Override
        public boolean canSpreadInto(@NonNull BlockGetter level, @NonNull BlockPos sourcePos, MultifaceSpreader.@NonNull SpreadPos spreadPos) {
            if (!this.lichen.active) {
                return false;
            }
            BlockPos support = spreadPos.pos().relative(spreadPos.face());
            if (!level.getBlockState(support).is(EcologicaTags.Blocks.LICHEN_SUPPORTS)) {
                return false;
            }
            return super.canSpreadInto(level, sourcePos, spreadPos);
        }
    }
}
