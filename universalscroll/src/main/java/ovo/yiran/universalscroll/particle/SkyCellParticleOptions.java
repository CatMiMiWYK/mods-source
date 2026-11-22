package ovo.yiran.universalscroll.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import ovo.yiran.universalscroll.registry.ModParticles;

/**
 * 天幕格粒子参数：哪一场演出、第几列第几行、存活多久。
 * <p>
 * 颜色不放在参数里——每一格每 tick 都从客户端本地的帧数据里取，
 * 这样服务端只需要在开场时同步一次幕布位置。
 */
public record SkyCellParticleOptions(int showId, int col, int row, int life) implements ParticleOptions {
    public static final MapCodec<SkyCellParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("show_id").forGetter(SkyCellParticleOptions::showId),
            Codec.INT.fieldOf("col").forGetter(SkyCellParticleOptions::col),
            Codec.INT.fieldOf("row").forGetter(SkyCellParticleOptions::row),
            Codec.INT.fieldOf("life").forGetter(SkyCellParticleOptions::life)
    ).apply(instance, SkyCellParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkyCellParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SkyCellParticleOptions::showId,
                    ByteBufCodecs.VAR_INT, SkyCellParticleOptions::col,
                    ByteBufCodecs.VAR_INT, SkyCellParticleOptions::row,
                    ByteBufCodecs.VAR_INT, SkyCellParticleOptions::life,
                    SkyCellParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return ModParticles.SKY_CELL.get();
    }
}
