package ovo.yiran.universalscroll.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** 天幕格粒子类型。 */
public class SkyCellParticleType extends ParticleType<SkyCellParticleOptions> {
    public SkyCellParticleType() {
        super(false);
    }

    @Override
    public MapCodec<SkyCellParticleOptions> codec() {
        return SkyCellParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, SkyCellParticleOptions> streamCodec() {
        return SkyCellParticleOptions.STREAM_CODEC;
    }
}
