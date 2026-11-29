package com.allen6297.ecologica.lichen;

import org.jspecify.annotations.NonNull;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A weighted blockstate pool, the same shape as a multipart {@code apply} list:
 * each entry is {@code { "data": &lt;blockstate&gt;, "weight": n }}.
 */
public record LichenFinishPool(@NonNull WeightedList<BlockState> entries) {
    public static final Codec<LichenFinishPool> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            WeightedList.nonEmptyCodec(BlockState.CODEC).fieldOf("entries").forGetter(LichenFinishPool::entries)
    ).apply(instance, LichenFinishPool::new));

    public @NonNull BlockState pick(@NonNull RandomSource random) {
        return this.entries.getRandomOrThrow(random);
    }
}
