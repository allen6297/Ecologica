package com.allen6297.ecologica.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.allen6297.ecologica.block.DwarfSpruce;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The second growth stage of a spruce sapling, inside a lichen woodland, is a dwarf tree.
 */
@Mixin(SaplingBlock.class)
public class SaplingBlockMixin {
    @Inject(method = "advanceTree", at = @At("HEAD"), cancellable = true)
    private void ecologica$dwarfSpruce(ServerLevel level, BlockPos pos, BlockState state, RandomSource random, CallbackInfo callback) {
        if (DwarfSpruce.tryReplaceGrowth(level, pos, state)) {
            callback.cancel();
        }
    }
}
