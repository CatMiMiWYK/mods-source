package ovo.yiran.universalscroll.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.logic.SkyScreenSpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 天幕视频纹理：把片源里的 JPEG 帧解码后上传成一张 DynamicTexture。
 * <p>
 * 每个片源各自持有一张 960×510 纹理与一条解码流水线，因此同一时间可以播两部不同的片子
 * （例如露天影院在放片，旁边有人自己开了一块天幕）。幕布的每颗粒子只负责采样自己那一小块，
 * 画质取决于纹理分辨率而不是粒子数量。
 * <p>
 * 解码全部在后台线程，按播放头提前预取；解码跟不上时沿用上一帧，主线程永远不做 JPEG 解码。
 */
public final class SkyScreenVideo {
    private SkyScreenVideo() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");

    /** 单个片源缓存帧数（每帧 int[960*510] ≈ 1.96 MB，10 帧约 20 MB 堆内存）。 */
    private static final int CACHE = 10;
    /** 播放头之后预取多少帧。 */
    private static final int LOOKAHEAD = 6;
    /** 同时保留多少张片源纹理；超出的按最近使用时间回收。 */
    private static final int MAX_PLAYBACKS = 4;
    private static final long IDLE_RELEASE_TICKS = 600L;

    private static final Map<String, Playback> PLAYBACKS = new HashMap<>();
    private static ExecutorService worker;
    private static final ResourceLocation FALLBACK_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    private static final class Playback {
        final String clipId;
        final ResourceLocation textureId;
        final DynamicTexture texture;
        final VideoRenderType renderType;
        final Map<Integer, int[]> frames = new LinkedHashMap<>(16, 0.75F, true);
        final Set<Integer> pending = new HashSet<>();
        int uploaded = -1;
        int playhead = -1;
        long lastUsed;

        Playback(String clipId, ResourceLocation textureId, DynamicTexture texture) {
            this.clipId = clipId;
            this.textureId = textureId;
            this.texture = texture;
            this.renderType = new VideoRenderType(clipId);
        }
    }

    /**
     * 每个片源一个渲染类型：粒子引擎按渲染类型分批，绑纹理发生在 {@code begin} 里，
     * 所以想同时播两部片子就必须让它们落在不同的批次上。
     */
    public static final class VideoRenderType implements ParticleRenderType {
        private final String clipId;

        VideoRenderType(String clipId) {
            this.clipId = clipId;
        }

        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            // 必须写深度：原版云层在粒子之后渲染，粒子不写深度就会被云整片盖在脸上。
            RenderSystem.depthMask(true);
            RenderSystem.setShaderTexture(0, textureId(clipId));
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "UNIVERSALSCROLL_SKY_VIDEO_" + clipId.toUpperCase(Locale.ROOT);
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof VideoRenderType type && type.clipId.equals(this.clipId);
        }

        @Override
        public int hashCode() {
            return clipId.hashCode() * 31 + 0x5C1D;
        }
    }

    /** 渲染阶段不能创建纹理，这里只查表；没就绪时退回一张原版白图（此时粒子本身也不会画）。 */
    public static ResourceLocation textureId(String clipId) {
        Playback playback = PLAYBACKS.get(normalize(clipId));
        return playback == null ? FALLBACK_TEXTURE : playback.textureId;
    }

    /** 渲染阶段只查表，不存在时返回 null，由粒子侧决定退化为全息格栅批次。 */
    public static ParticleRenderType renderType(String clipId) {
        Playback playback = PLAYBACKS.get(normalize(clipId));
        return playback == null ? null : playback.renderType;
    }

    /** 该片源的纹理里是否已经有真实画面（首帧解码完成前不画，避免一片黑块）。 */
    public static boolean hasFrame(String clipId) {
        Playback playback = PLAYBACKS.get(normalize(clipId));
        return playback != null && playback.uploaded >= 0;
    }

    public static int playhead(String clipId) {
        Playback playback = PLAYBACKS.get(normalize(clipId));
        return playback == null ? -1 : playback.playhead;
    }

    private static String normalize(String clipId) {
        return SkyPack.sanitizeId(clipId);
    }

    private static Playback ensurePlayback(String clipId) {
        String id = normalize(clipId);
        Playback existing = PLAYBACKS.get(id);
        if (existing != null) {
            return existing;
        }
        if (worker == null) {
            worker = Executors.newFixedThreadPool(2, r -> {
                Thread t = new Thread(r, "universalscroll-sky-decoder");
                t.setDaemon(true);
                return t;
            });
        }
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(
                UniversalScroll.MODID, "sky_video/" + id);
        DynamicTexture texture = new DynamicTexture(SkyScreenSpec.TEX_W, SkyScreenSpec.TEX_H, false);
        Minecraft.getInstance().getTextureManager().register(location, texture);
        Playback playback = new Playback(id, location, texture);
        PLAYBACKS.put(id, playback);
        return playback;
    }

    /** 主线程每 tick 调用一次：登记播放头、预取后续帧、把当前帧传上显存。 */
    public static void tick(String clipId, int frame, long gameTime) {
        String id = normalize(clipId);
        Playback playback = ensurePlayback(id);
        playback.lastUsed = gameTime;
        SkyPack pack = SkyClips.get(id);
        if (pack == null) {
            return;
        }
        int f = Math.floorMod(frame, pack.frames());
        playback.playhead = f;
        prefetch(playback, pack, f);
        upload(playback, f);
    }

    private static void prefetch(Playback playback, SkyPack pack, int frame) {
        synchronized (playback.frames) {
            for (int d = 0; d <= LOOKAHEAD; d++) {
                int f = Math.floorMod(frame + d, pack.frames());
                if (!playback.frames.containsKey(f) && playback.pending.add(f)) {
                    final int index = f;
                    worker.submit(() -> decode(playback, pack, index));
                }
            }
        }
    }

    private static void decode(Playback playback, SkyPack pack, int index) {
        try {
            BufferedImage image = ImageIO.read(pack.frameStream(index));
            if (image == null) {
                return;
            }
            int w = SkyScreenSpec.TEX_W;
            int h = SkyScreenSpec.TEX_H;
            int[] pixels = new int[w * h];
            image.getRGB(0, 0, w, h, pixels, 0, w);
            synchronized (playback.frames) {
                playback.pending.remove(index);
                playback.frames.put(index, pixels);
                Iterator<Integer> it = playback.frames.keySet().iterator();
                while (playback.frames.size() > CACHE && it.hasNext()) {
                    int eldest = it.next();
                    if (eldest == playback.playhead) {
                        continue;
                    }
                    it.remove();
                }
            }
        } catch (Exception e) {
            synchronized (playback.frames) {
                playback.pending.remove(index);
            }
            if (index == 0) {
                LOGGER.error("[universalscroll] 天幕片源 {} 首帧解码失败", playback.clipId, e);
            }
        }
    }

    private static void upload(Playback playback, int frame) {
        if (frame == playback.uploaded) {
            return;
        }
        int[] pixels;
        synchronized (playback.frames) {
            pixels = playback.frames.get(frame);
        }
        if (pixels == null) {
            return;
        }
        NativeImage image = playback.texture.getPixels();
        int w = SkyScreenSpec.TEX_W;
        int h = SkyScreenSpec.TEX_H;
        int i = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int c = pixels[i++];
                // BufferedImage 给的是 ARGB；NativeImage 的 setPixelRGBA 要 ABGR（红在最低字节）。
                image.setPixelRGBA(x, y, (c & 0xFF00FF00) | ((c & 0xFF) << 16) | ((c >> 16) & 0xFF));
            }
        }
        playback.texture.upload();
        playback.uploaded = frame;
    }

    /** 回收长时间没用到的片源纹理，避免玩家来回切片源把显存堆满。 */
    public static void sweep(long gameTime) {
        if (PLAYBACKS.size() <= MAX_PLAYBACKS) {
            return;
        }
        List<Playback> idle = new ArrayList<>(PLAYBACKS.values());
        idle.removeIf(p -> gameTime - p.lastUsed < IDLE_RELEASE_TICKS);
        idle.sort(Comparator.comparingLong(p -> p.lastUsed));
        for (Playback playback : idle) {
            if (PLAYBACKS.size() <= MAX_PLAYBACKS) {
                break;
            }
            PLAYBACKS.remove(playback.clipId);
            synchronized (playback.frames) {
                playback.frames.clear();
                playback.pending.clear();
            }
            Minecraft.getInstance().getTextureManager().release(playback.textureId);
            playback.texture.close();
            LOGGER.info("[universalscroll] 回收天幕纹理 {}", playback.clipId);
        }
    }
}
