package ovo.yiran.universalscroll.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** 草书字墙粒子类型。 */
public class InkWallParticleType extends ParticleType<InkWallParticleOptions> {
    public InkWallParticleType() {
        super(false);
    }

    @Override
    public MapCodec<InkWallParticleOptions> codec() {
        return InkWallParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, InkWallParticleOptions> streamCodec() {
        return InkWallParticleOptions.STREAM_CODEC;
    }
}
