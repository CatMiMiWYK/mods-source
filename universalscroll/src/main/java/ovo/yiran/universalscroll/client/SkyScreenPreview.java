package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import ovo.yiran.universalscroll.logic.SkyScreenSpec;
import ovo.yiran.universalscroll.net.SkyScreenAdjustPayload;
import ovo.yiran.universalscroll.particle.SkyCellParticleOptions;

import java.util.Locale;

/**
 * 天幕预览态：像机械动力的蓝图炮，先在空中摆一块「全息蓝图」把朝向调好，再右键确认开演。
 * <p>
 * 星幕在打开预览的那一刻按玩家视线方向定位，之后以自身中心为轴，可以在 X / Y / Z 三个轴上
 * 分别旋转倾角：Ctrl+滚轮 切当前轴，滚轮 在当前轴上转，Alt+滚轮 缩放。
 * 预览期间不显示真实视频，只有蓝白半透明的格栅与扫描带，方便对着天空判读边界。
 */
public final class SkyScreenPreview {
    private SkyScreenPreview() {
    }

    private static final int PREVIEW_LIFE = 12000;
    private static final String[] AXIS_NAMES = {"X 俯仰轴", "Y 偏航轴", "Z 翻滚轴"};

    /** 预览粒子用的 showId 一律为负，0 预留给「还没开始」的场合。 */
    private static int nextSession = -1;
    private static int activeSession = 0;
    private static int ticks;

    /** 打开预览时定下的基准摆放（中心 + 三根轴），之后所有旋转都绕它做。 */
    private static Vec3 baseCenter = Vec3.ZERO;
    private static Vec3 baseRight = Vec3.ZERO;
    private static Vec3 baseUp = Vec3.ZERO;
    private static Vec3 baseNormal = Vec3.ZERO;

    private static double rotX;
    private static double rotY;
    private static double rotZ;
    private static int axis;
    private static double scale = SkyScreenSpec.DEFAULT_SCALE;

    /** 当前选中的片源与候选列表；列表在每次打开预览时重扫一次配置目录。 */
    private static java.util.List<String> sources = java.util.List.of(SkyClips.BUILTIN);
    private static int sourceIndex;
    private static String lastSource = SkyClips.BUILTIN;

    private static Vec3 center = Vec3.ZERO;
    private static Vec3 rightAxis = Vec3.ZERO;
    private static Vec3 upAxis = Vec3.ZERO;
    private static float cell = (float) SkyScreenSpec.CELL;

    public static boolean isPreviewId(int showId) {
        return showId < 0;
    }

    public static boolean isActive() {
        return activeSession != 0;
    }

    public static Vec3 center() {
        return isActive() ? center : null;
    }

    public static Vec3 rightAxis() {
        return isActive() ? rightAxis : null;
    }

    public static Vec3 upAxis() {
        return isActive() ? upAxis : null;
    }

    public static float cellSize() {
        return cell;
    }

    /** 蓝图整体透明度：开场 0.4 秒淡入，之后在 0.8~1 之间缓慢呼吸。 */
    public static float alpha() {
        if (!isActive()) {
            return 0.0F;
        }
        float in = Math.min(1.0F, ticks / 8.0F);
        float breathe = 0.86F + 0.14F * Mth.sin(ticks * 0.09F);
        return in * breathe;
    }

    /** 横向扫描带：每隔 5 tick 往下扫，被扫到的行更亮。 */
    public static float scanline(int row) {
        int band = (ticks / 5) % (SkyScreenSpec.GRID_H + 12);
        int delta = Math.abs(row - band);
        return delta <= 2 ? 1.45F : 1.0F;
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) {
            return;
        }
        close(false, false);
        activeSession = nextSession--;
        ticks = 0;
        rotX = 0.0D;
        rotY = 0.0D;
        rotZ = 0.0D;
        axis = 0;
        scale = SkyScreenSpec.DEFAULT_SCALE;
        refreshSources();
        snapshot(player);
        spawnParticles(minecraft);
        player.displayClientMessage(
                Component.translatable("message.universalscroll.sky_screen.preview_on"), true);
    }

    /** 重新扫描片源目录，保留上次选中的片源；找不到时退回内置片源。 */
    private static void refreshSources() {
        SkyClips.refresh();
        sources = SkyClips.ids();
        int index = sources.indexOf(lastSource);
        sourceIndex = index < 0 ? 0 : index;
        SkyClips.ensure(currentVideoId());
    }

    public static String currentVideoId() {
        if (sources.isEmpty()) {
            return SkyClips.BUILTIN;
        }
        return sources.get(Math.floorMod(sourceIndex, sources.size()));
    }

    /** V 键：在「内置 + 本地 + 远程」全部片源之间循环，并立刻触发加载。 */
    public static void nextSource() {
        if (!isActive()) {
            return;
        }
        refreshSources();
        sourceIndex = Math.floorMod(sourceIndex + 1, sources.size());
        String id = currentVideoId();
        lastSource = id;
        SkyClips.ensure(id);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.player.displayClientMessage(
                    Component.translatable("message.universalscroll.sky_screen.source",
                            SkyClips.describe(id),
                            String.valueOf(sourceIndex + 1), String.valueOf(sources.size())), true);
        }
    }

    public static String sourceSummary() {
        return SkyClips.describe(currentVideoId());
    }

    public static void close(boolean confirmed) {
        close(confirmed, true);
    }

    private static void close(boolean confirmed, boolean notify) {
        if (notify && activeSession != 0 && Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.translatable(confirmed
                            ? "message.universalscroll.sky_screen.confirmed"
                            : "message.universalscroll.sky_screen.preview_off"), true);
        }
        activeSession = 0;
        ticks = 0;
    }

    /** 按玩家此刻的视线方向，在固定距离上摆出基准幕面。 */
    private static void snapshot(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        baseCenter = eye.add(look.scale(SkyScreenSpec.DEFAULT_DISTANCE));
        baseNormal = look.scale(-1.0D).normalize();
        Vec3 worldUp = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 up = worldUp.subtract(baseNormal.scale(worldUp.dot(baseNormal)));
        if (up.lengthSqr() < 1.0E-6D) {
            up = new Vec3(0.0D, 0.0D, 1.0D);
        }
        baseUp = up.normalize();
        // 横轴取 up × normal：normal × up 会得到玩家左手方向，画面会左右镜像。
        baseRight = baseUp.cross(baseNormal).normalize();
        applyRotation();
    }

    private static void spawnParticles(Minecraft minecraft) {
        if (minecraft.level == null) {
            return;
        }
        for (int row = 0; row < SkyScreenSpec.GRID_H; row++) {
            for (int col = 0; col < SkyScreenSpec.GRID_W; col++) {
                minecraft.level.addAlwaysVisibleParticle(
                        new SkyCellParticleOptions(activeSession, col, row, PREVIEW_LIFE),
                        true, baseCenter.x, baseCenter.y, baseCenter.z, 0.0D, 0.0D, 0.0D);
            }
        }
        // 四边外框：col = -1，row 0..3 = 上 / 下 / 左 / 右
        for (int edge = 0; edge < 4; edge++) {
            minecraft.level.addAlwaysVisibleParticle(
                    new SkyCellParticleOptions(activeSession, -1, edge, PREVIEW_LIFE),
                    true, baseCenter.x, baseCenter.y, baseCenter.z, 0.0D, 0.0D, 0.0D);
        }
    }

    /** 依次绕基准三轴旋转，得到当前幕面的朝向。 */
    private static void applyRotation() {
        Vec3 r = baseRight;
        Vec3 u = baseUp;
        Vec3 n = baseNormal;
        if (rotX != 0.0D) {
            r = rotate(r, baseRight, rotX);
            u = rotate(u, baseRight, rotX);
            n = rotate(n, baseRight, rotX);
        }
        if (rotY != 0.0D) {
            r = rotate(r, baseUp, rotY);
            u = rotate(u, baseUp, rotY);
            n = rotate(n, baseUp, rotY);
        }
        if (rotZ != 0.0D) {
            r = rotate(r, baseNormal, rotZ);
            u = rotate(u, baseNormal, rotZ);
            n = rotate(n, baseNormal, rotZ);
        }
        center = baseCenter;
        rightAxis = r.normalize();
        upAxis = u.normalize();
        cell = (float) (SkyScreenSpec.BASE_WIDTH * scale / SkyScreenSpec.GRID_W);
    }

    /** Rodrigues 旋转：把向量 v 绕单位轴 k 转 deg 度。 */
    private static Vec3 rotate(Vec3 v, Vec3 k, double deg) {
        double a = Math.toRadians(deg);
        double c = Math.cos(a);
        double s = Math.sin(a);
        return v.scale(c).add(k.cross(v).scale(s)).add(k.scale(k.dot(v) * (1.0D - c)));
    }

    public static void tick() {
        if (!isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            close(false, false);
            return;
        }
        ticks++;
        if (ticks == PREVIEW_LIFE - 400) {
            // 长时间开着预览时换一批新粒子，避免旧粒子到寿整块消失。
            activeSession = nextSession--;
            spawnParticles(minecraft);
        }
    }

    // ---------------- 滚轮与轴 ----------------

    /** Ctrl+滚轮：切当前轴。 */
    public static void cycleAxis(double delta) {
        axis = Math.floorMod(axis + (delta > 0.0D ? 1 : -1), 3);
    }

    /** 滚轮：在当前轴上转倾角。 */
    public static void rotateAxis(double delta) {
        double step = delta > 0.0D ? 2.0D : -2.0D;
        switch (axis) {
            case 0 -> rotX = wrap(rotX + step);
            case 1 -> rotY = wrap(rotY + step);
            default -> rotZ = wrap(rotZ + step);
        }
        applyRotation();
    }

    /** Alt+滚轮：缩放。 */
    public static void scaleBy(double delta) {
        scale = Mth.clamp(scale + (delta > 0.0D ? 0.05D : -0.05D),
                SkyScreenSpec.MIN_SCALE, SkyScreenSpec.MAX_SCALE);
        applyRotation();
    }

    private static double wrap(double value) {
        double v = value % 360.0D;
        if (v > 180.0D) {
            v -= 360.0D;
        } else if (v < -180.0D) {
            v += 360.0D;
        }
        return v;
    }

    /** 右键（或 Enter）确认：把整块幕面的实际摆放与所选片源发给服务端。 */
    public static void confirm() {
        if (!isActive()) {
            return;
        }
        // 开预览的那一次右键会一直按着几 tick，这里挡掉它，避免刚打开就被自己确认掉。
        if (ticks < 6) {
            return;
        }
        String videoId = currentVideoId();
        SkyPack pack = SkyClips.get(videoId);
        if (pack == null) {
            // 片源还没就绪（多半是远程片源仍在下载）：不关预览，继续等，绝不拿黑幕开演。
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                minecraft.player.displayClientMessage(
                        Component.translatable("message.universalscroll.sky_screen.not_ready",
                                SkyClips.describe(videoId)), true);
            }
            SkyClips.ensure(videoId);
            return;
        }
        PacketDistributor.sendToServer(new SkyScreenAdjustPayload(
                (float) center.x, (float) center.y, (float) center.z,
                (float) rightAxis.x, (float) rightAxis.y, (float) rightAxis.z,
                (float) upAxis.x, (float) upAxis.y, (float) upAxis.z,
                (float) scale, videoId, pack.durationTicks()));
        lastSource = videoId;
        close(true);
    }

    public static void renderHud(GuiGraphics graphics) {
        if (!isActive()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        var font = minecraft.font;
        String title = "【天幕 · 预览模式】蓝图";
        String line0 = String.format(Locale.ROOT, "当前轴：%s    尺寸 %.2fx", AXIS_NAMES[axis], scale);
        // 每个轴前面挂一个 ◀，标出滚轮此刻作用在哪个轴上。
        String line1 = String.format(Locale.ROOT, "%sX %+.0f°    %sY %+.0f°    %sZ %+.0f°",
                axis == 0 ? "◀ " : "  ", rotX,
                axis == 1 ? "◀ " : "  ", rotY,
                axis == 2 ? "◀ " : "  ", rotZ);
        String line2 = "Ctrl+滚轮 切轴    滚轮 转倾角    Alt+滚轮 缩放";
        String line3 = "V 切换片源    右键 / Enter 确认开演    Esc / Backspace 取消";
        String line4 = String.format(Locale.ROOT, "片源 %d/%d：%s",
                sourceIndex + 1, Math.max(1, sources.size()), sourceSummary());
        int x = 6;
        int y = 6;
        graphics.fill(x - 3, y - 3, x + 366, y + 76, 0xA0102030);
        graphics.drawString(font, title, x, y, 0x9BD8FF, true);
        graphics.drawString(font, line0, x, y + 13, 0xEAF4FF, true);
        graphics.drawString(font, line1, x, y + 26, 0xAFC8DC, true);
        graphics.drawString(font, line2, x, y + 39, 0xAFC8DC, true);
        graphics.drawString(font, line3, x, y + 52, 0x9BE8A0, true);
        graphics.drawString(font, line4, x, y + 65, 0xFFD98A, true);
    }
}
