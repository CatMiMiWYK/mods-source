package ovo.yiran.universalscroll.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.particle.InkGlyphParticleType;
import ovo.yiran.universalscroll.particle.SkyCellParticleType;
import ovo.yiran.universalscroll.particle.InkWallParticleType;

/** 粒子类型注册。 */
public final class ModParticles {
    private ModParticles() {
    }

    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, UniversalScroll.MODID);

    public static final DeferredHolder<ParticleType<?>, InkGlyphParticleType> INK_GLYPH =
            PARTICLE_TYPES.register("ink_glyph", InkGlyphParticleType::new);

    /** 天幕格粒子：一格一颗粒子，颜色由客户端本地帧数据驱动。 */
    public static final DeferredHolder<ParticleType<?>, SkyCellParticleType> SKY_CELL =
            PARTICLE_TYPES.register("sky_cell", SkyCellParticleType::new);

    /** 草书字墙（1024x1024 / 8x8 格 / 每格 128px）。 */
    public static final DeferredHolder<ParticleType<?>, InkWallParticleType> INK_WALL =
            PARTICLE_TYPES.register("ink_wall", InkWallParticleType::new);
}
