package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import ovo.yiran.universalscroll.logic.SkyScreenSpec;
import ovo.yiran.universalscroll.net.SkyScreenPayload;
import ovo.yiran.universalscroll.particle.SkyCellParticleOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端天幕演出：开场时按网格一次性铺满粒子，之后只靠本地视频纹理换帧。
 * <p>
 * 每颗粒子自己采样共享纹理中的一小块，因此一场 4896 个粒子的演出全程不需要任何逐帧网络包，
 * 画面细节是 960×510 的视频像素而不是每格一个纯色块。
 * <p>
 * 每场演出绑定一个片源 id：服务端只广播「哪部片子 + 摆在哪」，画面由客户端本地的片源包解码。
 */
public final class SkyScreenShow {
    private SkyScreenShow() {
    }

    private static final Map<Integer, Show> SHOWS = new HashMap<>();
    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");

    private static final class Show {
        final ClientLevel level;
        final long startTick;
        final int duration;
        final float cell;
        final Vec3 right;
        final Vec3 up;
        final String clipId;
        final int fps;

        Show(ClientLevel level, long startTick, int duration, float cell, Vec3 right, Vec3 up,
             String clipId, int fps) {
            this.level = level;
            this.startTick = startTick;
            this.duration = duration;
            this.cell = cell;
            this.right = right;
            this.up = up;
            this.clipId = clipId;
            this.fps = fps;
        }

        int elapsed() {
            return (int) (level.getGameTime() - startTick);
        }
    }

    public static void start(SkyScreenPayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            LOGGER.warn("[universalscroll] 天幕跳过：当前不在世界内");
            return;
        }
        String requested = SkyPack.sanitizeId(payload.videoId());
        SkyPack pack = SkyClips.get(requested);
        String clipId = requested;
        if (pack == null) {
            // 缺片源时回退内置片源：位置、时长照旧，只是内容不同，绝不整块空白。
            clipId = SkyClips.BUILTIN;
            pack = SkyClips.get(clipId);
            LOGGER.warn("[universalscroll] 本地缺少片源 {}，回退内置片源", requested);
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(
                        Component.translatable("message.universalscroll.sky_screen.missing_video", requested),
                        true);
            }
        }
        int fps = pack != null ? pack.fps() : SkyScreenSpec.FPS;
        if (pack == null) {
            LOGGER.warn("[universalscroll] 天幕跳过：连内置片源都不不可用");
            return;
        }
        SkyScreenPreview.close(false);
        Vec3 center = new Vec3(payload.centerX(), payload.centerY(), payload.centerZ());
        Vec3 right = new Vec3(payload.rightX(), payload.rightY(), payload.rightZ());
        Vec3 up = new Vec3(payload.upX(), payload.upY(), payload.upZ());
        float cell = payload.cell();
        int duration = payload.durationTicks() > 0 ? payload.durationTicks() : pack.durationTicks();
        Show show = new Show(level, level.getGameTime(), duration, cell, right, up, clipId, fps);
        SHOWS.put(payload.showId(), show);

        double halfW = (SkyScreenSpec.GRID_W - 1) * 0.5D * cell;
        double halfH = (SkyScreenSpec.GRID_H - 1) * 0.5D * cell;
        int life = duration + 60;

        for (int row = 0; row < SkyScreenSpec.GRID_H; row++) {
            double du = halfH - row * cell;
            for (int col = 0; col < SkyScreenSpec.GRID_W; col++) {
                double dr = col * cell - halfW;
                Vec3 p = center.add(right.scale(dr)).add(up.scale(du));
                // 必须传 force=true：不带布尔的重载内部是 (force=false, decreased=true)，
                // 仍会走 32 格距离剔除，幕布在 50+ 格外会被整块丢掉、一个粒子都不剩。
                level.addAlwaysVisibleParticle(
                        new SkyCellParticleOptions(payload.showId(), col, row, life),
                        true, p.x, p.y, p.z, 0.0D, 0.0D, 0.0D);
            }
        }
        LOGGER.info("[universalscroll] 天幕铺开 showId={} 片源={} 网格={}x{} 帧数={} 粒子={} 格宽={} 中心=({}, {}, {})",
                payload.showId(), clipId, SkyScreenSpec.GRID_W, SkyScreenSpec.GRID_H, pack.frames(),
                SkyScreenSpec.GRID_W * SkyScreenSpec.GRID_H, cell,
                (int) center.x, (int) center.y, (int) center.z);
    }

    public static void tick() {
        ClientLevel current = Minecraft.getInstance().level;
        if (SHOWS.isEmpty()) {
            // 没有演出时也要回收纹理，否则玩家切过一堆片源后显存只增不减。
            SkyScreenVideo.sweep(current == null ? 0L : current.getGameTime());
            return;
        }
        // 切换维度/退出世界后立刻丢掉旧演出，避免继续持有已卸载的关卡。
        SHOWS.entrySet().removeIf(entry -> entry.getValue().level != current
                || entry.getValue().elapsed() > entry.getValue().duration + 60);
        if (SHOWS.isEmpty()) {
            return;
        }
        // 一个片源每 tick 只驱动一次解码：同一片源有多场演出时，以最晚开始的那场为准。
        Map<String, Show> driving = new HashMap<>();
        for (Show show : SHOWS.values()) {
            int elapsed = show.elapsed();
            if (elapsed < 0 || elapsed > show.duration) {
                continue;
            }
            Show previous = driving.get(show.clipId);
            if (previous == null || show.startTick > previous.startTick) {
                driving.put(show.clipId, show);
            }
        }
        long gameTime = current == null ? 0L : current.getGameTime();
        for (Show show : driving.values()) {
            int elapsed = show.elapsed();
            int frame = (int) ((long) elapsed * show.fps / 20L);
            SkyScreenVideo.tick(show.clipId, frame, gameTime);
        }
        SkyScreenVideo.sweep(gameTime);
    }

    public static boolean isPlaying() {
        return !SHOWS.isEmpty();
    }

    /** 幕面当前透明度：开场 0.5 秒淡入、收尾 1.2 秒淡出，其余时间全不透明。 */
    public static int alphaAt(int showId) {
        Show show = SHOWS.get(showId);
        if (show == null) {
            return 0;
        }
        int elapsed = show.elapsed();
        if (elapsed < 0 || elapsed > show.duration) {
            return 0;
        }
        float fadeIn = Math.min(1.0F, elapsed / 10.0F);
        float fadeOut = Math.min(1.0F, (show.duration - elapsed) / 24.0F);
        float fade = Math.max(0.0F, Math.min(fadeIn, fadeOut));
        return Math.max(0, Math.min(255, (int) (fade * 255.0F)));
    }

    public static Vec3 rightAxis(int showId) {
        Show show = SHOWS.get(showId);
        return show == null ? null : show.right;
    }

    public static Vec3 upAxis(int showId) {
        Show show = SHOWS.get(showId);
        return show == null ? null : show.up;
    }

    public static float cellSize(int showId) {
        Show show = SHOWS.get(showId);
        return show == null ? (float) SkyScreenSpec.CELL : show.cell;
    }

    /** 该场演出播放的片源 id；粒子据此选择纹理与渲染批次。 */
    public static String clipOf(int showId) {
        Show show = SHOWS.get(showId);
        return show == null ? SkyClips.BUILTIN : show.clipId;
    }

    /** 正在演出的场次数，供命令与调试日志使用。 */
    public static int activeShows() {
        return SHOWS.size();
    }
}
