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
 * 墨字粒子参数：glyph 为字形图集序号，rgb 为颜色，size 为世界尺寸，life 为寿命（tick），
 * seed 同时用于确定汇聚散布方向；第 17 位（0x10000）置位表示“印/星”这类不参与墨色变深的对象。
 */
public record InkGlyphParticleOptions(int glyph, int rgb, float size, int life, int seed) implements ParticleOptions {
    public static final int STYLE_BIT = 0x10000;

    public static final MapCodec<InkGlyphParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.fieldOf("glyph").forGetter(InkGlyphParticleOptions::glyph),
            Codec.INT.fieldOf("rgb").forGetter(InkGlyphParticleOptions::rgb),
            Codec.FLOAT.fieldOf("size").forGetter(InkGlyphParticleOptions::size),
            Codec.INT.fieldOf("life").forGetter(InkGlyphParticleOptions::life),
            Codec.INT.fieldOf("seed").forGetter(InkGlyphParticleOptions::seed)
    ).apply(instance, InkGlyphParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, InkGlyphParticleOptions> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, InkGlyphParticleOptions::glyph,
                    ByteBufCodecs.VAR_INT, InkGlyphParticleOptions::rgb,
                    ByteBufCodecs.FLOAT, InkGlyphParticleOptions::size,
                    ByteBufCodecs.VAR_INT, InkGlyphParticleOptions::life,
                    ByteBufCodecs.VAR_INT, InkGlyphParticleOptions::seed,
                    InkGlyphParticleOptions::new);

    public boolean decorative() {
        return (seed & STYLE_BIT) != 0;
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticles.INK_GLYPH.get();
    }
}
