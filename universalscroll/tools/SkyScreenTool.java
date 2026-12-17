import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * 离线工具：把 ffmpeg 抽出的 64x34 RGB 原始帧转换成 RGB565 二进制，
 * 并生成“天空幕布”整体效果预览图与网格采样示意图。
 */
public final class SkyScreenTool {
    private static final int W = 64;
    private static final int H = 34;
    private static final int FPS = 12;
    private static final double SCREEN_WIDTH = 80.0D;
    private static final double CELL = SCREEN_WIDTH / W;
    private static final double DISTANCE = 50.0D;
    private static final double HEIGHT = 33.0D;

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args.length > 0 ? args[0] : ".");
        Path raw = base.resolve("art/tmp/sky/frames64x34.rgb");
        Path bin = base.resolve("src/main/resources/assets/universalscroll/sky_screen/frames.bin");
        Path preview = base.resolve("art/preview/sky_screen_preview.png");

        byte[] rawBytes = Files.readAllBytes(raw);
        int cellBytes = W * H * 3;
        int frameCount = rawBytes.length / cellBytes;
        System.out.println("frames = " + frameCount);

        short[][] frames = new short[frameCount][W * H];
        for (int f = 0; f < frameCount; f++) {
            int baseIdx = f * cellBytes;
            for (int i = 0; i < W * H; i++) {
                int r = rawBytes[baseIdx + i * 3] & 0xFF;
                int g = rawBytes[baseIdx + i * 3 + 1] & 0xFF;
                int b = rawBytes[baseIdx + i * 3 + 2] & 0xFF;
                int[] c = grade(r, g, b);
                int r5 = c[0] >> 3;
                int g6 = c[1] >> 2;
                int b5 = c[2] >> 3;
                frames[f][i] = (short) ((r5 << 11) | (g6 << 5) | b5);
            }
        }

        Files.createDirectories(bin.getParent());
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(bin.toFile()))) {
            out.writeInt(0x54535331); // TSS1
            out.writeInt(W);
            out.writeInt(H);
            out.writeInt(frameCount);
            out.writeInt(FPS);
            for (short[] frame : frames) {
                for (short v : frame) {
                    out.writeShort(v & 0xFFFF);
                }
            }
        }
        System.out.println("bin bytes = " + Files.size(bin));

        Files.createDirectories(preview.getParent());
        BufferedImage image = renderPreview(frames);
        ImageIO.write(image, "png", preview.toFile());
        System.out.println("preview = " + preview);
    }

    /** 轻提亮 + 增饱和，让粒子幕布在白天天空下也能看清层次。 */
    private static int[] grade(int r, int g, int b) {
        double rf = Math.pow(r / 255.0D, 0.88D);
        double gf = Math.pow(g / 255.0D, 0.90D);
        double bf = Math.pow(b / 255.0D, 0.90D);
        double lum = 0.299D * rf + 0.587D * gf + 0.114D * bf;
        double sat = 1.22D;
        rf = clamp01(lum + (rf - lum) * sat) * 255.0D;
        gf = clamp01(lum + (gf - lum) * sat) * 255.0D;
        bf = clamp01(lum + (bf - lum) * sat) * 255.0D;
        return new int[]{
                (int) Math.min(255.0D, rf + 6.0D),
                (int) Math.min(255.0D, gf + 6.0D),
                (int) Math.min(255.0D, bf + 6.0D)};
    }

    private static double clamp01(double v) {
        return Math.max(0.0D, Math.min(1.0D, v));
    }

    // ---------------------------------------------------------------- preview

    private static BufferedImage renderPreview(short[][] frames) {
        int width = 1600;
        int sceneH = 720;
        int height = 1080;
        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x070B14));
        g.fillRect(0, 0, width, height);

        BufferedImage sky = renderSkyScene(frames[96], width, sceneH);
        g.drawImage(sky, 0, 0, null);

        drawGridPanel(g, frames[96], 40, 796, 6, "网格采样 64 × 34（第 8.0 秒）");

        drawThumb(g, frames[0], 540, 806, 2, "0.0s");
        drawThumb(g, frames[180], 540 + 180, 806, 2, "15.0s");
        drawThumb(g, frames[300], 540 + 360, 806, 2, "25.0s");

        String[] lines = {
                "幕布 80 × 42.5 格 · 1.25 方块/格",
                "悬于前方 50 格、上方 33 格",
                "仰角 13°–47°，底边高于地平线",
                "粒子 64 × 34 = 2,176 个/帧",
                "播放 12 fps · 全片 31.4 秒",
                "数据 RGB565 · 377 帧 · 1.64 MB",
                "粒子满亮、边缘柔化形成点阵",
                "预览为离线合成，游戏内逐帧上色"
        };
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 17));
        for (int i = 0; i < lines.length; i++) {
            g.setColor(i < 3 ? new Color(0xD6E2F2) : new Color(0x94A8C2));
            g.drawString(lines[i], 1130, 806 + i * 26);
        }

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 26));
        g.setColor(new Color(0xF2F6FF));
        g.drawString("红星·天幕 — 天空粒子幕布", 40, 46);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g.setColor(new Color(0xA9BCD4));
        g.drawString("离线预览（主画面为第 8.0 秒帧）", 42, 72);

        g.dispose();
        return canvas;
    }

    private static BufferedImage renderSkyScene(short[] frame, int width, int sceneH) {
        BufferedImage scene = new BufferedImage(width, sceneH, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scene.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 天空渐变
        for (int y = 0; y < sceneH; y++) {
            double t = y / (double) sceneH;
            int top = lerpColor(0x081426, 0x2F5E85, Math.pow(t, 0.85D));
            int bottom = lerpColor(0x0D1B2E, 0x1B3550, t);
            g.setColor(new Color(t < 0.72D ? top : bottom));
            g.drawLine(0, y, width, y);
        }
        // 星星
        Random rnd = new Random(20261115L);
        for (int i = 0; i < 240; i++) {
            int x = rnd.nextInt(width);
            int y = rnd.nextInt((int) (sceneH * 0.68D));
            int a = 40 + rnd.nextInt(150);
            g.setColor(new Color(255, 255, 255, a));
            g.fillRect(x, y, 1, 1);
        }
        // 远山剪影
        int ridge = (int) (sceneH * 0.84D);
        g.setColor(new Color(0x0A1220));
        g.fillRect(0, ridge + 20, width, sceneH - ridge - 20);
        g.setColor(new Color(0x121E2E));
        Polygon p = new Polygon();
        p.addPoint(0, ridge + 26);
        for (int x = 0; x <= width; x += 40) {
            double h = Math.sin(x * 0.006D) * 26.0D + Math.sin(x * 0.017D + 1.3D) * 12.0D;
            p.addPoint(x, (int) (ridge + 22 - h));
        }
        p.addPoint(width, ridge + 26);
        g.fillPolygon(p);
        g.dispose();

        // 逐格填充实心方块（每格比格距大 12%，与游戏内的粒子尺寸一致，拼成连续幕面）
        int[] pix = ((DataBufferInt) scene.getRaster().getDataBuffer()).getData();
        double pitch = Math.toRadians(35.0D);
        double fovY = Math.toRadians(52.0D);
        double focal = (sceneH / 2.0D) / Math.tan(fovY / 2.0D);

        double[] center = {0.0D, HEIGHT, DISTANCE};
        double[] n = normalize(new double[]{-center[0], -center[1], -center[2]});
        double[] upWorld = {0.0D, 1.0D, 0.0D};
        double[] u = normalize(new double[]{
                upWorld[0] - n[0] * dot(upWorld, n),
                upWorld[1] - n[1] * dot(upWorld, n),
                upWorld[2] - n[2] * dot(upWorld, n)});
        double[] r = normalize(cross(n, u));

        for (int row = 0; row < H; row++) {
            for (int col = 0; col < W; col++) {
                double offR = (col - (W - 1) / 2.0D) * CELL;
                double offU = ((H - 1) / 2.0D - row) * CELL;
                double[] pos = {
                        center[0] + r[0] * offR + u[0] * offU,
                        center[1] + r[1] * offR + u[1] * offU,
                        center[2] + r[2] * offR + u[2] * offU};
                double[] a = project(pos, pitch, focal, width, sceneH);
                if (a == null) {
                    continue;
                }
                double[] bRight = project(new double[]{
                        pos[0] + r[0] * CELL, pos[1] + r[1] * CELL, pos[2] + r[2] * CELL},
                        pitch, focal, width, sceneH);
                double[] bUp = project(new double[]{
                        pos[0] + u[0] * CELL, pos[1] + u[1] * CELL, pos[2] + u[2] * CELL},
                        pitch, focal, width, sceneH);
                double px = Math.hypot(bRight[0] - a[0], bRight[1] - a[1]);
                double py = Math.hypot(bUp[0] - a[0], bUp[1] - a[1]);
                double radius = Math.max(1.8D, Math.max(px, py) * 0.80D);
                int rgb = frame[row * W + col] & 0xFFFF;
                int rr = ((rgb >> 11) & 31) * 255 / 31;
                int gg = ((rgb >> 5) & 63) * 255 / 63;
                int bb = (rgb & 31) * 255 / 31;
                fillCell(pix, width, sceneH, a[0], a[1], px * 1.12D, py * 1.12D, rr, gg, bb);
            }
        }
        return scene;
    }

    private static void fillCell(int[] pix, int width, int height, double cx, double cy,
                                 double w, double h, int r, int g, int b) {
        int halfW = Math.max(1, (int) Math.round(w / 2.0D));
        int halfH = Math.max(1, (int) Math.round(h / 2.0D));
        int color = (r << 16) | (g << 8) | b;
        int x0 = Math.max(0, (int) Math.round(cx) - halfW);
        int x1 = Math.min(width - 1, (int) Math.round(cx) + halfW - 1);
        int y0 = Math.max(0, (int) Math.round(cy) - halfH);
        int y1 = Math.min(height - 1, (int) Math.round(cy) + halfH - 1);
        for (int y = y0; y <= y1; y++) {
            int i = y * width;
            for (int x = x0; x <= x1; x++) {
                pix[i + x] = color;
            }
        }
    }

    private static double[] project(double[] p, double pitch, double focal, int width, int height) {
        double cy = Math.cos(pitch);
        double sy = Math.sin(pitch);
        double[] dir = {0.0D, sy, cy};
        double[] up = {0.0D, cy, -sy};
        double[] right = {1.0D, 0.0D, 0.0D};
        double cz = dot(p, dir);
        if (cz < 1.0D) {
            return null;
        }
        double cx = dot(p, right);
        double cyy = dot(p, up);
        return new double[]{width / 2.0D + focal * cx / cz, height / 2.0D - focal * cyy / cz};
    }

    private static void splat(float[] layerA, float[] layerR, float[] layerG, float[] layerB,
                              int width, int height, double cx, double cy, double radius,
                              int r, int g, int b) {
        int x0 = Math.max(0, (int) Math.floor(cx - radius));
        int x1 = Math.min(width - 1, (int) Math.ceil(cx + radius));
        int y0 = Math.max(0, (int) Math.floor(cy - radius));
        int y1 = Math.min(height - 1, (int) Math.ceil(cy + radius));
        double inv = 1.0D / (radius * radius);
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double dx = x + 0.5D - cx;
                double dy = y + 0.5D - cy;
                double d2 = (dx * dx + dy * dy) * inv;
                if (d2 > 1.0D) {
                    continue;
                }
                double cover = Math.exp(-2.4D * d2);
                float a = (float) (cover * 0.96D);
                int i = y * width + x;
                float keep = 1.0F - a;
                layerA[i] = a + layerA[i] * keep;
                layerR[i] = r * a + layerR[i] * keep;
                layerG[i] = g * a + layerG[i] * keep;
                layerB[i] = b * a + layerB[i] * keep;
            }
        }
    }

    private static void drawGridPanel(Graphics2D g, short[] frame, int x, int y, int cell, String title) {
        int gap = 1;
        int pitch = cell + gap;
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 17));
        g.setColor(new Color(0xDCE6F4));
        g.drawString(title, x, y - 12);
        for (int row = 0; row < H; row++) {
            for (int col = 0; col < W; col++) {
                int rgb = frame[row * W + col] & 0xFFFF;
                g.setColor(new Color(
                        ((rgb >> 11) & 31) * 255 / 31,
                        ((rgb >> 5) & 63) * 255 / 63,
                        (rgb & 31) * 255 / 31));
                g.fillRect(x + col * pitch, y + row * pitch, cell, cell);
            }
        }
        g.setColor(new Color(0x1D2738));
        g.drawRect(x - 1, y - 1, W * pitch + 1, H * pitch + 1);
    }

    private static void drawThumb(Graphics2D g, short[] frame, int x, int y, int cell, String label) {
        int pitch = cell + 1;
        for (int row = 0; row < H; row++) {
            for (int col = 0; col < W; col++) {
                int rgb = frame[row * W + col] & 0xFFFF;
                g.setColor(new Color(
                        ((rgb >> 11) & 31) * 255 / 31,
                        ((rgb >> 5) & 63) * 255 / 63,
                        (rgb & 31) * 255 / 31));
                g.fillRect(x + col * pitch, y + row * pitch, cell, cell);
            }
        }
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g.setColor(new Color(0x9FB3CC));
        g.drawString(label, x, y + H * pitch + 18);
    }

    private static int lerpColor(int a, int b, double t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{
                a[1] * b[2] - a[2] * b[1],
                a[2] * b[0] - a[0] * b[2],
                a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] normalize(double[] v) {
        double len = Math.sqrt(dot(v, v));
        return new double[]{v[0] / len, v[1] / len, v[2] / len};
    }
}

