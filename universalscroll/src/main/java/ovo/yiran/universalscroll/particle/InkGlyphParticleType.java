package ovo.yiran.universalscroll.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** 自定义墨字粒子类型。 */
public class InkGlyphParticleType extends ParticleType<InkGlyphParticleOptions> {
    public InkGlyphParticleType() {
        super(false);
    }

    @Override
    public MapCodec<InkGlyphParticleOptions> codec() {
        return InkGlyphParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, InkGlyphParticleOptions> streamCodec() {
        return InkGlyphParticleOptions.STREAM_CODEC;
    }
}
