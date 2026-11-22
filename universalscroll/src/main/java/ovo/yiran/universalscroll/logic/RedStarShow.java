package ovo.yiran.universalscroll.logic;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.particle.InkGlyphParticleOptions;
import ovo.yiran.universalscroll.particle.InkWallParticleOptions;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 五角星的 42.6 秒场景演出（服务端时间轴）。
 * <p>
 * 0–6s 星火环绕 / 6–16s 行军尘土 + 白浪滔天 / 16s 墨点汇聚成手稿 /
 * 20–31s 打鱼船与碣石 / 27s 落款红印 / 30–35s 秋风扫过 / 34s 墨雾散开 /
 * 38–42.6s 换了人间：全场汇成大红星再淡出。
 * <p>
 * 另有一条贯穿全程的环绕粒子带（内环 + 外环 + 穹顶），在字阵出现后向版面收拢，
 * 收尾时向外散开，保证「从环境里聚成形」。
 */
public final class RedStarShow {
    private RedStarShow() {
    }

    public static final int DURATION_TICKS = 852;

    private static final int COLS = 14;
    private static final int ROWS = 5;
    /** 列距 4.0：列与列之间留 33% 空白，竖着读才分得清每一列。 */
    private static final double COL_STEP = 4.0D;
    /** 字距 3.1：同一列内上下几乎贴住，视觉上连成一行竖排。 */
    private static final double ROW_STEP = 3.1D;
    /**
     * 版面距离。36 格时整页（标题 + 5 行正文，约 19 格高、50 格宽）正好落在
     * 70° 垂直视野内：底边贴着地平线，顶边约 30°，站着不动就能从下往上把整页读完。
     */
    private static final double PAGE_DISTANCE = 36.0D;
    /**
     * 单字边长（格）。字形粒子的 quadSize 是「半径」，实际宽度是两倍，
     * 所以这里 1.5 对应的屏幕方块约 3 格，配 3.6 的字距留下 20% 空隙。
     */
    private static final float GLYPH = 1.5F;
    /** 版心底边离地高度，保证站在平地上不会有一行埋进土里。 */
    private static final double PAGE_BOTTOM = 2.6D;
    private static final int INK_RGB = 0xFFF2DF;

    private static final int RED = 0xE0342A;
    private static final int ORANGE = 0xF06A22;
    private static final int GOLD = 0xF2C24A;
    private static final int FOAM = 0xEAF2F6;
    private static final int SILHOUETTE = 0x101418;

    private static final List<Show> SHOWS = new ArrayList<>();

    private static final class Show {
        final ServerLevel level;
        final ServerPlayer player;
        final Vec3 eye;
        final Vec3 ground;
        final Vec3 forward;
        final Vec3 right;
        final long startTick;
        long lastT = -1L;

        Show(ServerLevel level, ServerPlayer player, Vec3 eye, Vec3 ground, Vec3 forward, Vec3 right, long startTick) {
            this.level = level;
            this.player = player;
            this.eye = eye;
            this.ground = ground;
            this.forward = forward;
            this.right = right;
            this.startTick = startTick;
        }

        long elapsed() {
            return level.getGameTime() - startTick;
        }
    }

    public static void start(ServerLevel level, Player player) {
        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0.0D, look.z);
        if (forward.lengthSqr() < 1.0E-4D) {
            forward = new Vec3(0.0D, 0.0D, 1.0D);
        }
        forward = forward.normalize();
        Vec3 right = forward.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        Vec3 eye = player.getEyePosition().add(forward.scale(PAGE_DISTANCE));
        Vec3 ground = new Vec3(player.getX(), player.getY() + 0.15D, player.getZ());
        ServerPlayer serverPlayer = player instanceof ServerPlayer sp ? sp : null;
        Show show = new Show(level, serverPlayer, eye, ground, forward, right, level.getGameTime());
        SHOWS.add(show);
        // 起手画面立即生效，不依赖第一次 tick。
        // 注意：声音必须发在玩家自己身上。之前发在 34 格外的字阵位置，超过 16 格默认传播距离，
        // 服务端根本不会给玩家发包，所以听不见。
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                UniversalScroll.RED_STAR_MUSIC.get(), SoundSource.RECORDS, 2.0F, 1.0F);
        burst(level, show, 40, 1.6D, 0xE0342A, 0.9F);
    }

    public static void tickAll() {
        if (SHOWS.isEmpty()) {
            return;
        }
        SHOWS.removeIf(show -> show.level.getServer() == null || show.elapsed() > DURATION_TICKS);
        for (Show show : SHOWS) {
            ServerLevel level = show.level;
            long t = show.elapsed();
            long last = show.lastT;
            if (t < 0) {
                continue;
            }
            if (t < 120L && t % 4L == 0L) {
                sparks(level, show);
            }
            if (t >= 120L && t < 320L && t % 3L == 0L) {
                march(level, show, t);
            }
            if (t >= 40L && t < 270L && t % 2L == 0L) {
                rain(level, show, t);
            }
            if (t >= 120L && t < 335L && t % 8L == 0L) {
                waves(level, show, t);
            }
            if (t >= 380L && t < 620L && t % 10L == 0L) {
                boats(level, show, t);
            }
            if (t >= 400L && t < 620L && t % 10L == 0L) {
                cliff(level, show, t);
            }
            if (crossed(t, last, 440L)) {
                cliffText(level, show);
            }
            if (t >= 598L && t < 690L && t % 2L == 0L) {
                wind(level, show, t);
            }
            if (t <= 840L && t % 4L == 0L) {
                ambient(level, show, t);
            }
            if (t >= 60L && t <= 320L) {
                wall(level, show, t);
            }
            if (crossed(t, last, 320L)) {
                manuscript(level, show);
            }
            if (crossed(t, last, 540L)) {
                seal(level, show);
            }
            if (crossed(t, last, 680L)) {
                mist(level, show);
            }
            if (crossed(t, last, 760L)) {
                star(level, show);
            }
            if (t > 760L && t % 5L == 0L) {
                burst(level, show, 4, 1.1D, 0xE0342A, 0.8F);
            }
            show.lastT = t;
        }
    }

    private static boolean crossed(long t, long last, long cue) {
        return t >= cue && last < cue;
    }

    /**
     * 远处粒子必须走 longDistance 单发。
     * <p>
     * 原版 {@code ServerLevel#sendParticles(type, x, y, z, ...)} 内部是
     * {@code player.blockPosition().closerToCenterThan(pos, 32.0)}，超过 32 格的玩家直接跳过、
     * 连包都不发。字阵在 {@link #PAGE_DISTANCE} 数十格外，所以正文、落款、收尾大红星以前全部丢失，
     * 表现就是「星形挂不上、有时空白」。这里改用带 longDistance 的重载，半径放宽到 512 格，
     * 同时让客户端不做距离剔除。
     */
    private static void sendFar(ServerLevel level, Show show, ParticleOptions options,
                                double x, double y, double z, int count,
                                double dx, double dy, double dz, double speed) {
        if (show.player != null) {
            level.sendParticles(show.player, options, true, x, y, z, count, dx, dy, dz, speed);
        } else {
            level.sendParticles(options, x, y, z, count, dx, dy, dz, speed);
        }
    }

    private static void sendFar(ServerLevel level, Show show, ParticleOptions options, Vec3 p) {
        sendFar(level, show, options, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    // ---------------- cues ----------------

    private static void sparks(ServerLevel level, Show show) {
        for (int i = 0; i < 6; i++) {
            double angle = (show.elapsed() * 0.11D) + i * Math.PI / 3.0D;
            double radius = 1.5D + (i % 2) * 0.6D;
            double x = show.ground.x + Math.cos(angle) * radius;
            double z = show.ground.z + Math.sin(angle) * radius;
            double y = show.ground.y + 0.2D + (i % 3) * 0.45D;
            sendFar(level, show, dust(0xE0342A, 0.85F), x, y, z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            if (i % 3 == 0) {
                sendFar(level, show, ParticleTypes.END_ROD, x, y + 0.2D, z, 1, 0.0D, 0.01D, 0.0D, 0.0D);
            }
        }
    }

    private static void march(ServerLevel level, Show show, long t) {
        double progress = (t - 120L) / 200.0D;
        double distance = -2.5D + progress * 9.0D;
        for (int file = 0; file < 5; file++) {
            double offset = (file - 2) * 0.55D;
            Vec3 p = show.ground.add(show.forward.scale(distance)).add(show.right.scale(offset));
            sendFar(level, show, dust(0x8C949B, 0.9F), p.x, p.y + 0.1D, p.z, 1, 0.0D, 0.02D, 0.0D, 0.0D);
            if (file % 2 == 0) {
                sendFar(level, show, dust(0xC8342A, 0.65F), p.x, p.y + 1.15D, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 「大雨落幽燕」：斜向雨幕 + 地面溅水。 */
    private static void rain(ServerLevel level, Show show, long t) {
        for (int i = 0; i < 5; i++) {
            double offX = (level.random.nextDouble() - 0.5D) * 22.0D;
            double offZ = (level.random.nextDouble() - 0.5D) * 22.0D;
            double height = 8.0D + level.random.nextDouble() * 6.0D;
            Vec3 p = show.ground.add(offX, height, offZ);
            // count = 0 时 dx/dy/dz 是方向，最后一个参数是速度：向右下的斜雨。
            sendFar(level, show, ParticleTypes.RAIN, p.x, p.y, p.z, 0,
                    0.28D, -0.92D, 0.0D, 0.55D);
        }
        if (t % 6L == 0L) {
            for (int i = 0; i < 3; i++) {
                double offX = (level.random.nextDouble() - 0.5D) * 18.0D;
                double offZ = (level.random.nextDouble() - 0.5D) * 18.0D;
                sendFar(level, show, ParticleTypes.SPLASH,
                        show.ground.x + offX, show.ground.y + 0.05D, show.ground.z + offZ,
                        1, 0.12D, 0.08D, 0.12D, 0.0D);
            }
        }
    }

    /** 「白浪滔天」：四周起伏的白色浪墙，浪尖带碎沫。 */
    private static void waves(ServerLevel level, Show show, long t) {
        double progress = (t - 120L) / 215.0D;
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3.0D;
            double r = 7.0D + 2.2D * Math.sin(t * 0.12D + i * 1.3D);
            double h = 0.6D + 1.7D * Math.max(0.0D, Math.sin(t * 0.09D + i * 0.9D)) + progress * 1.1D;
            Vec3 p = show.ground.add(Math.cos(a) * r, h, Math.sin(a) * r);
            sendFar(level, show, ParticleTypes.CLOUD, p.x, p.y, p.z, 1, 0.0D, 0.04D, 0.0D, 0.01D);
            if (i % 2 == 0) {
                sendFar(level, show, dust(FOAM, 0.5F), p.x, p.y + 0.3D, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 「秦皇岛外打鱼船」：远处水面漂着的小船剪影，随浪起伏。 */
    private static void boats(ServerLevel level, Show show, long t) {
        for (int b = 0; b < 3; b++) {
            double lateral = (b - 1) * 17.0D + (b % 2 == 0 ? 3.5D : -2.5D);
            double forward = 19.0D + (b % 3) * 3.5D;
            Vec3 base = show.ground.add(show.right.scale(lateral)).add(show.forward.scale(forward));
            double bob = Math.sin(t * 0.07D + b * 1.7D) * 0.22D;
            for (int i = -1; i <= 1; i++) {
                Vec3 p = base.add(show.right.scale(i * 0.9D))
                        .add(0.0D, 0.45D + bob + Math.abs(i) * 0.12D, 0.0D);
                sendFar(level, show, dust(SILHOUETTE, 0.9F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            for (int i = 0; i < 3; i++) {
                Vec3 p = base.add(0.0D, 1.0D + i * 0.5D + bob, 0.0D);
                sendFar(level, show, dust(0x2A2F36, 0.7F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 「东临碣石」：海面浮起的巨岩剪影，由深色粒子缓慢堆高。 */
    private static void cliff(ServerLevel level, Show show, long t) {
        Vec3 base = show.ground.add(show.right.scale(-16.0D)).add(show.forward.scale(14.0D));
        double grow = Math.min(1.0D, (t - 400L) / 120.0D);
        for (int i = 0; i < 9; i++) {
            double u = i / 8.0D - 0.5D;
            double top = 5.2D * (1.0D - Math.abs(u) * 1.5D) * grow;
            for (int k = 0; k < 4; k++) {
                double y = 0.2D + k * 1.3D;
                if (y > top) {
                    break;
                }
                Vec3 p = base.add(show.right.scale(u * 7.0D))
                        .add(0.0D, y + (t % 5) * 0.06D, (i % 3) * 0.25D);
                sendFar(level, show, dust(SILHOUETTE, 1.3F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 石上浮现的竖排淡金字。 */
    private static void cliffText(ServerLevel level, Show show) {
        String text = "东临碣石";
        Vec3 base = show.ground.add(show.right.scale(-16.0D)).add(show.forward.scale(14.0D));
        for (int i = 0; i < text.length(); i++) {
            Vec3 p = base.add(0.0D, 5.4D - i * 1.7D, 0.0D);
            int idx = InkGlyphs.index(text.charAt(i));
            if (idx < 0) {
                continue;
            }
            sendFar(level, show, new InkGlyphParticleOptions(idx, GOLD, 1.7F, 300, idx * 7 + i),
                    p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /** 「萧瑟秋风今又是」：斜向扫过的风丝与落叶。 */
    private static void wind(ServerLevel level, Show show, long t) {
        boolean fromLeft = (t / 24L) % 2L == 0L;
        Vec3 dir = show.right.scale(fromLeft ? 1.0D : -1.0D);
        for (int i = 0; i < 6; i++) {
            double offX = fromLeft ? -13.0D : 13.0D;
            double offZ = (level.random.nextDouble() - 0.5D) * 20.0D;
            double y = 1.5D + level.random.nextDouble() * 5.0D;
            Vec3 p = show.ground.add(offX, y, offZ);
            sendFar(level, show, ParticleTypes.ASH, p.x, p.y, p.z, 0, dir.x, -0.15D, dir.z, 0.55D);
            if (i % 3 == 0) {
                sendFar(level, show, ParticleTypes.CHERRY_LEAVES, p.x, p.y, p.z, 0,
                        dir.x, -0.10D, dir.z, 0.60D);
            }
        }
    }

    /**
     * 草书字墙：玩家左右两侧 + 身后各立起几列竖排草书，越往外越大越淡，
     * 在楷书正文出现之前先铺满一圈背景。每 12 tick 立起一列，5 列 / 侧。
     */
    private static void wall(ServerLevel level, Show show, long t) {
        long start = 60L;
        if ((t - start) % 12L != 0L) {
            return;
        }
        long step = (t - start) / 12L;
        int side = (step % 2L == 0L) ? 1 : -1;
        int c = (int) (step / 2L);
        if (c > 4) {
            return;
        }
        String chars = InkGlyphs.wallText();
        if (chars.isEmpty()) {
            chars = InkGlyphs.POEM;
        }
        double theta = 0.78D + c * 0.21D;
        double radius = 11.5D + c * 1.2D;
        Vec3 center = show.ground
                .add(show.forward.scale(Math.cos(theta) * radius))
                .add(show.right.scale(side * Math.sin(theta) * radius));
        for (int r = 0; r < 9; r++) {
            int pick = Math.floorMod(r * 7 + c * 5 + (side > 0 ? 0 : 3), chars.length());
            int idx = InkGlyphs.wallIndex(chars.charAt(pick));
            float size = 2.6F + (r % 3) * 0.5F + (c % 2) * 0.35F;
            int tint = switch ((r + c) % 4) {
                case 0 -> 0xE4D6B4;
                case 1 -> 0xB7A47E;
                case 2 -> 0xCBB173;
                default -> 0xF0E6CC;
            };
            Vec3 p = center.add(0.0D, 2.0D + r * 2.9D + (c % 2) * 0.45D, 0.0D)
                    .add(show.right.scale(r % 2 == 0 ? 0.55D : -0.55D));
            // 字墙只负责「聚成手稿」的过渡：寿命统一截到 330 tick，正好在手稿落板（320）时散尽，
            // 否则十几格外的巨型草书会一直压在手稿页面上，实机看起来就是两套字重叠。
            int life = (int) Math.max(24L, 330L - t);
            sendFar(level, show, new InkWallParticleOptions(idx, tint, size, life,
                            idx * 31 + r * 7 + c),
                    p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // 更远一层小字，拉出纵深
        for (int r = 0; r < 4; r++) {
            int pick = Math.floorMod(r * 11 + c * 3 + 7, chars.length());
            int idx = InkGlyphs.wallIndex(chars.charAt(pick));
            Vec3 p = center.add(show.forward.scale(4.5D)).add(0.0D, 4.0D + r * 5.2D, 0.0D);
            int life = (int) Math.max(24L, 330L - t);
            sendFar(level, show, new InkWallParticleOptions(idx, 0x9E8E6E, 1.7F, life,
                            idx * 17 + r),
                    p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    /**
     * 环绕粒子：脚下内环（大而稀）+ 外圈大半径环带（小而密）+ 顶部稀疏星点。
     * 字阵出现后整圈向版面收拢并抬升，760 之后向外散开淡出。
     */
    private static void ambient(ServerLevel level, Show show, long t) {
        double converge = t <= 320L ? 0.0D : Math.min(1.0D, (t - 320L) / 220.0D);
        double disperse = t > 760L ? (t - 760L) / 90.0D : 0.0D;
        double spread = 1.0D + disperse * 0.9D;
        double spin = t * 0.02D;

        double lift = converge * 12.0D;
        double towardEdge = PAGE_DISTANCE * 0.55D * converge;

        // 内环：脚下星火环带，缓慢旋转
        for (int i = 0; i < 4; i++) {
            double a = spin * 1.4D + i * Math.PI / 2.0D;
            double r = (5.4D - converge * 2.6D) * spread;
            Vec3 p = show.ground.add(Math.cos(a) * r, 0.25D + (i % 2) * 0.25D + lift * 0.15D,
                    Math.sin(a) * r).add(show.forward.scale(towardEdge * 0.5D));
            sendFar(level, show, dust(i == 0 ? GOLD : RED, 1.6F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // 外圈环带：半径十几到二十几格，小而密，颜色分层
        for (int i = 0; i < 6; i++) {
            double a = -spin * 0.8D + i * Math.PI / 3.0D + 0.4D;
            double r = (15.0D + (i % 3) * 2.6D) * spread;
            double y = 0.6D + (i % 4) * 0.8D + converge * 4.0D;
            Vec3 p = show.ground.add(Math.cos(a) * r, y, Math.sin(a) * r)
                    .add(show.forward.scale(towardEdge));
            int col = i % 3 == 0 ? ORANGE : (i % 2 == 0 ? RED : GOLD);
            sendFar(level, show, dust(col, 0.7F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        // 穹顶：稀疏星点，向下落，与字阵衔接
        for (int i = 0; i < 3; i++) {
            double a = spin * 0.5D + i * 2.399D;
            double r = (6.0D + (i % 3) * 4.0D) * spread;
            double y = 9.0D + (i % 4) * 2.0D + converge * 6.0D - converge * converge * 4.0D;
            Vec3 p = show.ground.add(Math.cos(a) * r, y, Math.sin(a) * r)
                    .add(show.forward.scale(towardEdge));
            sendFar(level, show, dust(i == 1 ? GOLD : RED, 0.55F), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    private static void manuscript(ServerLevel level, Show show) {
        for (int i = 0; i < 40; i++) {
            double a = i * 2.399D;
            double r = 3.0D + (i % 6) * 1.5D;
            Vec3 p = show.eye.add(show.right.scale(Math.cos(a) * r))
                    .add(new Vec3(0.0D, Math.sin(a) * r * 0.75D, 0.0D));
            sendFar(level, show, dust(0x1A1A1C, 1.4F), p);
        }

        Vec3 center = pageCenter(show);
        double cx = (COLS - 1) / 2.0D;

        // 标题横排，占整页最上面一行（行 0），保证不会被挤出视野。
        double titleHalf = (InkGlyphs.TITLE.length() - 1) / 2.0D;
        for (int i = 0; i < InkGlyphs.TITLE.length(); i++) {
            Vec3 p = center.add(show.right.scale((i - titleHalf) * COL_STEP))
                    .add(0.0D, rowY(0), 0.0D);
            put(level, show, p, InkGlyphs.TITLE.charAt(i), INK_RGB, GLYPH * 1.15F, 360, 500 + i);
        }

        // 正文：全词 64 字，每列 5 字、从右往左排，占行 1..5，13 列刚好放下
        String poem = InkGlyphs.POEM;
        for (int i = 0; i < poem.length(); i++) {
            int col = i / ROWS;
            int row = i % ROWS;
            Vec3 p = center.add(show.right.scale((cx - col) * COL_STEP))
                    .add(0.0D, rowY(row + 1), 0.0D);
            put(level, show, p, poem.charAt(i), INK_RGB, GLYPH, 360, i * 7 + col);
        }

        // 落款：最左一列从下往上写「毛泽东」，上方压红印
        String author = InkGlyphs.AUTHOR;
        for (int i = 0; i < author.length(); i++) {
            Vec3 p = center.add(show.right.scale((cx - (COLS - 1)) * COL_STEP))
                    .add(0.0D, rowY(5 - i), 0.0D);
            put(level, show, p, author.charAt(i), 0xE8E2D2, GLYPH * 0.8F, 360, 700 + i);
        }
        Vec3 sealPos = center.add(show.right.scale((cx - (COLS - 1)) * COL_STEP))
                .add(0.0D, rowY(2), 0.0D);
        sendFar(level, show, new InkGlyphParticleOptions(
                InkGlyphs.index(InkGlyphs.SEAL), 0xD0201A, GLYPH * 0.85F, 360,
                InkGlyphParticleOptions.STYLE_BIT + 7), sealPos);
    }

    /** 整页 6 行（0=标题，1..5=正文）相对版心的竖直偏移，行 0 在最上。 */
    private static double rowY(int row) {
        return (2.5D - row) * ROW_STEP;
    }

    /** 版心中心：底边离地 {@link #PAGE_BOTTOM}，整页在玩家正前方 {@link #PAGE_DISTANCE} 格。 */
    private static Vec3 pageCenter(Show show) {
        // 行 0..5 共 5 个行距
        double pageHeight = ROWS * ROW_STEP;
        return show.ground
                .add(show.forward.scale(PAGE_DISTANCE))
                .add(0.0D, PAGE_BOTTOM + pageHeight * 0.5D, 0.0D);
    }

    /**
     * 放一个字。描边已经烘进字形图集（深色 2.9px + 暖白主墨），
     * 不再额外叠一层放大的深色粒子——那层会因为粒子绘制顺序不可控而盖在字上，
     * 实机看起来就是「每个字被描边糊成黑块」。
     */
    private static void put(ServerLevel level, Show show, Vec3 p, char c,
                            int rgb, float size, int life, int seed) {
        int idx = InkGlyphs.index(c);
        if (idx <= 0 && c != InkGlyphs.STAR) {
            return;
        }
        sendFar(level, show, new InkGlyphParticleOptions(idx, rgb, size, life, seed), p);
    }

    private static void seal(ServerLevel level, Show show) {
        double cx = (COLS - 1) / 2.0D;
        Vec3 p = pageCenter(show)
                .add(show.right.scale((cx - (COLS - 1)) * COL_STEP))
                .add(new Vec3(0.0D, rowY(2), 0.0D));
        sendFar(level, show, new InkGlyphParticleOptions(
                InkGlyphs.index(InkGlyphs.SEAL), 0xD0201A, GLYPH * 0.85F, 300,
                InkGlyphParticleOptions.STYLE_BIT + 7), p);
    }

    private static void mist(ServerLevel level, Show show) {
        for (int i = 0; i < 26; i++) {
            double dx = ((i % 6) - 2.5D) * 1.9D;
            double dy = ((i / 6) - 1.5D) * 1.9D;
            Vec3 p = show.eye.add(show.right.scale(dx))
                    .add(new Vec3(0.0D, dy, 0.0D))
                    .add(show.forward.scale(0.2D));
            sendFar(level, show, ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z,
                    1, 0.6D, 0.4D, 0.6D, 0.02D);
            if (i % 3 == 0) {
                sendFar(level, show, dust(0x2A2A2E, 0.8F), p.x, p.y, p.z,
                        1, 0.12D, 0.1D, 0.12D, 0.0D);
            }
        }
    }

    private static void star(ServerLevel level, Show show) {
        Vec3 p = show.eye.add(new Vec3(0.0D, 0.25D, 0.0D));
        sendFar(level, show, new InkGlyphParticleOptions(
                InkGlyphs.index(InkGlyphs.STAR), 0xE01B1B, 7.0F, 92,
                InkGlyphParticleOptions.STYLE_BIT + 11), p);
    }

    private static void burst(ServerLevel level, Show show, int count, double radius, int rgb, float size) {
        for (int i = 0; i < count; i++) {
            double a = i * 2.399D;
            double r = radius * Math.sqrt((i + 1.0D) / count);
            Vec3 p = show.ground.add(show.right.scale(Math.cos(a) * r))
                    .add(show.forward.scale(Math.sin(a) * r * 0.6D));
            sendFar(level, show, dust(rgb, size), p.x, p.y + 1.0D + (i % 4) * 0.25D, p.z,
                    1, 0.0D, 0.02D, 0.0D, 0.0D);
        }
    }

    private static DustParticleOptions dust(int rgb, float size) {
        Vector3f color = new Vector3f(
                ((rgb >> 16) & 0xFF) / 255.0F,
                ((rgb >> 8) & 0xFF) / 255.0F,
                (rgb & 0xFF) / 255.0F);
        return new DustParticleOptions(color, size);
    }
}
