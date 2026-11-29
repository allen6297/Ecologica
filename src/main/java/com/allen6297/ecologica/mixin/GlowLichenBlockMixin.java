package com.allen6297.ecologica.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.allen6297.ecologica.block.SproutedGlowLichenBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Vanilla glow lichen in 26.3 does not random-tick, and its class does not override the tick methods.
 * The tick lives on {@link BlockBehaviour}. Invited biomes need it so ordinary lichen can sprout.
 */
@Mixin(BlockBehaviour.class)
public class GlowLichenBlockMixin {
    @Inject(method = "isRandomlyTicking", at = @At("HEAD"), cancellable = true)
    private void ecologica$randomlyTicks(BlockState state, CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof GlowLichenBlock) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void ecologica$maySprout(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo callback) {
        if ((Object) this instanceof GlowLichenBlock) {
            SproutedGlowLichenBlock.onVanillaRandomTick(state, level, pos, random);
        }
    }
}
