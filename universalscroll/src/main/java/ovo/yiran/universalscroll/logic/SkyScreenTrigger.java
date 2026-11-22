package ovo.yiran.universalscroll.logic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.item.RedStarSkyItem;
import ovo.yiran.universalscroll.net.SkyScreenAdjustPayload;
import ovo.yiran.universalscroll.net.SkyScreenPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

/**
 * 服务端的天幕开场：接收客户端预览里摆好的幕面几何（片子 + 中心 + 两根轴 + 尺寸 + 时长），校验后广播一次。
 * <p>
 * 逐帧画面由客户端本地的片源包生成，所以整场演出只有这一个包；
 * 服务端不需要知道、也拿不到任何一帧画面。
 */
public final class SkyScreenTrigger {
    private SkyScreenTrigger() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");

    /** 只发给能看到这块幕布的玩家，避免全世界都为一处演出铺粒子。 */
    public static final double BROADCAST_RADIUS = 512.0D;
    /** 时长下限/上限：5 秒 ~ 30 分钟。 */
    public static final int MIN_DURATION = 100;
    public static final int MAX_DURATION = 36000;
    /** 内置片源 id，任何非法片源名都回退到它。 */
    public static final String BUILTIN_VIDEO = "builtin";

    public static void startPreview(ServerPlayer player, SkyScreenAdjustPayload adjust) {
        if (player.getCooldowns().isOnCooldown(UniversalScroll.RED_STAR_SKY.get())) {
            LOGGER.info("[universalscroll] 天幕确认被忽略：仍在冷却中");
            return;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 center = new Vec3(adjust.centerX(), adjust.centerY(), adjust.centerZ());
        // 客户端理论上不会乱发，但服务端必须兜底：位置必须在可达距离内、轴必须是单位向量。
        if (center.distanceTo(eye) < SkyScreenSpec.MIN_DISTANCE - 1.0D
                || center.distanceTo(eye) > SkyScreenSpec.MAX_DISTANCE + 20.0D) {
            LOGGER.warn("[universalscroll] 天幕确认被拒绝：中心距离异常 {}", center.distanceTo(eye));
            return;
        }
        Vec3 right = new Vec3(adjust.rightX(), adjust.rightY(), adjust.rightZ());
        Vec3 up = new Vec3(adjust.upX(), adjust.upY(), adjust.upZ());
        if (right.lengthSqr() < 1.0E-4D || up.lengthSqr() < 1.0E-4D) {
            LOGGER.warn("[universalscroll] 天幕确认被拒绝：轴向量退化");
            return;
        }
        right = right.normalize();
        up = up.normalize();
        float zoom = (float) Mth.clamp(adjust.scale(), SkyScreenSpec.MIN_SCALE, SkyScreenSpec.MAX_SCALE);
        float cell = (float) (SkyScreenSpec.BASE_WIDTH * zoom / SkyScreenSpec.GRID_W);
        String videoId = sanitizeVideoId(adjust.videoId());
        int duration = clampDuration(adjust.durationTicks());

        ServerLevel level = player.serverLevel();
        int sent = broadcast(level, center, right, up, cell, duration, videoId);

        LOGGER.info("[universalscroll] 天幕触发 片源={} 中心=({}, {}, {}) 距离={} 尺寸={} 格宽={} 时长={}t 广播={}人",
                videoId, (int) center.x, (int) center.y, (int) center.z,
                String.format(Locale.ROOT, "%.1f", center.distanceTo(eye)),
                String.format(Locale.ROOT, "%.2f", zoom), cell, duration, sent);
        if (!level.canSeeSky(player.blockPosition())) {
            LOGGER.warn("[universalscroll] 天幕提示：玩家当前看不到天空，幕布很可能被地形挡住");
        }

        // 配乐发在玩家自身位置：超过 16 格默认传播距离的声源不会发包。
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                UniversalScroll.RED_STAR_MUSIC.get(), SoundSource.RECORDS, 2.0F, 1.0F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.35F);
        player.getCooldowns().addCooldown(UniversalScroll.RED_STAR_SKY.get(), RedStarSkyItem.COOLDOWN_TICKS);
        player.displayClientMessage(
                Component.translatable("message.universalscroll.sky_screen.started"), true);
    }

    /**
     * 摆一块幕布并广播给附近玩家；返回实际发出的包数。
     * <p>
     * 露天影院等服务端活动复用这一条路径，保证「玩家自己开的天幕」和「活动开的天幕」
     * 在客户端看来是完全一样的演出。
     */
    public static int broadcast(ServerLevel level, Vec3 center, Vec3 right, Vec3 up,
                                float cell, int durationTicks, String videoId) {
        int showId = level.random.nextInt(1_000_000_000) + 1;
        SkyScreenPayload payload = new SkyScreenPayload(showId, sanitizeVideoId(videoId),
                (float) center.x, (float) center.y, (float) center.z,
                (float) right.x, (float) right.y, (float) right.z,
                (float) up.x, (float) up.y, (float) up.z,
                clampDuration(durationTicks), cell);
        int sent = 0;
        for (ServerPlayer target : level.players()) {
            if (target.distanceToSqr(center) <= BROADCAST_RADIUS * BROADCAST_RADIUS) {
                target.connection.send(payload);
                sent++;
            }
        }
        return sent;
    }

    /** 片源 id 白名单：只允许小写字母、数字、下划线、点和横线，长度 1..48。 */
    public static String sanitizeVideoId(String raw) {
        if (raw == null || raw.isBlank()) {
            return BUILTIN_VIDEO;
        }
        String id = raw.trim().toLowerCase(Locale.ROOT);
        if (id.length() > 48 || !id.matches("[a-z0-9_.-]+")) {
            LOGGER.warn("[universalscroll] 片源 id 非法，回退内置：{}", raw);
            return BUILTIN_VIDEO;
        }
        return id;
    }

    public static int clampDuration(int ticks) {
        return Mth.clamp(ticks <= 0 ? SkyScreenSpec.DURATION_TICKS : ticks, MIN_DURATION, MAX_DURATION);
    }
}
