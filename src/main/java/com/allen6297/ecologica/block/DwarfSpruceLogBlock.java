package com.allen6297.ecologica.block;

import com.allen6297.ecologica.registry.EcologicaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A short spruce trunk. An axe strips it. Both forms craft into spruce planks,
 * so the tree line is still useful spruce.
 */
public class DwarfSpruceLogBlock extends Block {
    private final boolean stripped;

    public static void strip(net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
        level.setBlock(pos, EcologicaBlocks.STRIPPED_DWARF_SPRUCE_LOG.get().defaultBlockState(), 3);
    }

    public DwarfSpruceLogBlock(BlockBehaviour.Properties properties, boolean stripped) {
        super(properties);
        this.stripped = stripped;
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (this.stripped || !stack.is(ItemTags.AXES)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            strip(level, pos);
            level.playSound(null, pos, SoundEvents.AXE_STRIP.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
            stack.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
