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
 * 草书字墙粒子参数：与手稿用同一套渲染实现，但取的是 1024x1024 / 8x8 格的草书图集。
 */
public record InkWallParticleOptions(int glyph, int rgb, float size, int life, int seed) implements ParticleOptions {

    public static final MapCodec<InkWallParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("glyph").forGetter(InkWallParticleOptions::glyph),
            Codec.INT.fieldOf("rgb").forGetter(InkWallParticleOptions::rgb),
            Codec.FLOAT.fieldOf("size").forGetter(InkWallParticleOptions::size),
            Codec.INT.fieldOf("life").forGetter(InkWallParticleOptions::life),
            Codec.INT.fieldOf("seed").forGetter(InkWallParticleOptions::seed)
    ).apply(instance, InkWallParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, InkWallParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, InkWallParticleOptions::glyph,
                    ByteBufCodecs.VAR_INT, InkWallParticleOptions::rgb,
                    ByteBufCodecs.FLOAT, InkWallParticleOptions::size,
                    ByteBufCodecs.VAR_INT, InkWallParticleOptions::life,
                    ByteBufCodecs.VAR_INT, InkWallParticleOptions::seed,
                    InkWallParticleOptions::new);

    @Override
    public ParticleType<?> getType() {
        return ModParticles.INK_WALL.get();
    }
}
