package ovo.yiran.universalscroll.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.registry.ModParticles;

/** 客户端粒子注册。 */
@EventBusSubscriber(modid = UniversalScroll.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModClientSetup {
    private ModClientSetup() {
    }

    @SubscribeEvent
    public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        // 手稿：16x16 格，每格 64px
        event.registerSpriteSet(ModParticles.INK_GLYPH.get(), sprites ->
                (options, level, x, y, z, dx, dy, dz) -> new InkGlyphParticle(level, x, y, z,
                        options.glyph(), options.rgb(), options.size(), options.life(), options.seed(),
                        16, sprites.get(0, 1)));
        // 草书字墙：8x8 格，每格 128px
        event.registerSpriteSet(ModParticles.INK_WALL.get(), sprites ->
                (options, level, x, y, z, dx, dy, dz) -> new InkGlyphParticle(level, x, y, z,
                        options.glyph(), options.rgb(), options.size(), options.life(), options.seed(),
                        8, sprites.get(0, 1)));
        // 天幕格：一格一颗粒子，采样共享的 960×510 视频纹理
        event.registerSpriteSet(ModParticles.SKY_CELL.get(), sprites ->
                (options, level, x, y, z, dx, dy, dz) ->
                        new SkyCellParticle(level, x, y, z, options));
    }
}
