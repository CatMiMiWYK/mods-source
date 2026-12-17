import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javax.imageio.ImageIO;

/**
 * 高精度刀模型生成器 + 离线渲染器。
 * 贴图 128x128，图集分区如下（UV = 像素 / 8）：
 *   BLADE_SIDE (0,0,16,64)    uv [0,0,2,8]
 *   SPINE      (16,0,8,64)    uv [2,0,3,8]
 *   EDGE       (24,0,8,64)    uv [3,0,4,8]
 *   GUARD      (32,0,32,32)   uv [4,0,8,4]
 *   GUARD_TRIM (64,0,16,16)   uv [8,0,10,2]
 *   GRIP       (80,0,16,32)   uv [10,0,12,4]
 *   GRIP2      (96,0,16,32)   uv [12,0,14,4]
 *   POMMEL     (112,0,16,16)  uv [14,0,16,2]
 *   ACCENT     (0,64,8,8)     uv [0,8,1,9]
 *   RIVET      (8,64,8,8)     uv [1,8,2,9]
 *   DARK       (16,64,8,8)    uv [2,8,3,9]
 */
public class AtlasTool {

    static final String ROOT = "D:/mod移植/2026-11-13/addons/universalscroll/src/main/resources/assets/universalscroll";
    static final String TEX = ROOT + "/textures/item";
    static final String MODELS = ROOT + "/models/item";
    static final String PREVIEW = "D:/mod移植/2026-11-13/addons/universalscroll/art/preview";

    static final int TEXSZ = 128;
    static final int UVDIV = 8; // 128 / 16

    static final int[] BLADE_SIDE = {0, 0, 16, 64};
    static final int[] SPINE = {16, 0, 8, 64};
    static final int[] EDGE = {24, 0, 8, 64};
    static final int[] GUARD = {32, 0, 32, 32};
    static final int[] GUARD_TRIM = {64, 0, 16, 16};
    static final int[] GRIP = {80, 0, 16, 32};
    static final int[] GRIP2 = {96, 0, 16, 32};
    static final int[] POMMEL = {112, 0, 16, 16};
    static final int[] ACCENT = {0, 64, 8, 8};
    static final int[] RIVET = {8, 64, 8, 8};
    static final int[] DARK = {16, 64, 8, 8};

    static String uv(int[] r) {
        return String.format(Locale.ROOT, "[%s, %s, %s, %s]",
                f(r[0] / (double) UVDIV), f(r[1] / (double) UVDIV),
                f((r[0] + r[2]) / (double) UVDIV), f((r[1] + r[3]) / (double) UVDIV));
    }

    static String f(double d) {
        String s = String.format(Locale.ROOT, "%.3f", d);
        while (s.contains(".") && s.endsWith("0")) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    static class Pal {
        Color metalL, metalD, edge, spine, guard, trim, grip, grip2, pommel, accent;
        Pal(Color ml, Color md, Color e, Color sp, Color g, Color t, Color gr, Color gr2, Color p, Color a) {
            metalL = ml; metalD = md; edge = e; spine = sp; guard = g; trim = t;
            grip = gr; grip2 = gr2; pommel = p; accent = a;
        }
    }

    static Pal silver() {
        return new Pal(c(0xC9, 0xD2, 0xDB), c(0x7E, 0x87, 0x92), c(0xF2, 0xF7, 0xFF), c(0x4E, 0x57, 0x62),
                c(0x3A, 0x40, 0x48), c(0xA8, 0xB2, 0xBC), c(0x3A, 0x2C, 0x22), c(0x66, 0x4C, 0x36),
                c(0xC2, 0xA0, 0x5A), c(0xE6, 0xEE, 0xF6));
    }

    static Pal charged() {
        return new Pal(c(0xBF, 0xE6, 0xF5), c(0x5C, 0x8F, 0xA8), c(0xD8, 0xFB, 0xFF), c(0x2E, 0x4E, 0x62),
                c(0x2B, 0x3A, 0x47), c(0x8F, 0xD6, 0xEC), c(0x26, 0x33, 0x42), c(0x3C, 0x52, 0x66),
                c(0xB9, 0xD8, 0xE8), c(0x9F, 0xF2, 0xFF));
    }

    static Pal sin(int i) {
        int[][] tab = {
                {0xD9C7F0, 0x7E6AA0, 0xEFE3FF, 0x4A3A63, 0x241B33, 0xB98BE8, 0x2C2238, 0x463659, 0xC8A0E8, 0xD9B8FF},
                {0xBFD9C0, 0x5F7A61, 0xE6F6E6, 0x32463A, 0x1B231C, 0x6FBF73, 0x232B23, 0x3A4A38, 0x9CC49F, 0xA8E8AC},
                {0xD9B4AC, 0x8A5A50, 0xFFDDD6, 0x5A2E28, 0x261412, 0xE04B4B, 0x2E1A18, 0x4A2C26, 0xC97F6E, 0xFF8A7A},
                {0xC6D2E0, 0x6E7F92, 0xE4EFFA, 0x3C4A5A, 0x1A2029, 0x8FA8C8, 0x22262D, 0x3A424E, 0xA9BBD4, 0xBFD3EA},
                {0xE0C27A, 0x8A6A22, 0xFFF0C0, 0x5A4412, 0x241C0E, 0xE8C36B, 0x2E2414, 0x4A3A1E, 0xE8C36B, 0xFFE08A},
                {0xD2A97C, 0x8A5A32, 0xFFE2C4, 0x5A3A1E, 0x241A12, 0xD98B4A, 0x2E2016, 0x4A3626, 0xC98A52, 0xF2A968},
                {0xE6B8C8, 0x99607A, 0xFFE4EF, 0x5F3244, 0x261820, 0xE86FA2, 0x2E1B22, 0x4A2C3A, 0xE890B4, 0xFFA8C8}
        };
        int[] t = tab[i];
        return new Pal(c2(t[0]), c2(t[1]), c2(t[2]), c2(t[3]), c2(t[4]), c2(t[5]),
                c2(t[6]), c2(t[7]), c2(t[8]), c2(t[9]));
    }

    static Color c(int r, int g, int b) { return new Color(r, g, b); }
    static Color c2(int rgb) { return new Color((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF); }

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || args[0].equals("gen")) {
            generateTextures();
            int n1 = writeModel(MODELS + "/short_arc_blade.json", "short_arc_blade_model", "short_arc_blade", false);
            int n2 = writeModel(MODELS + "/saligia_blade.json", "saligia_model_0", "saligia", true);
            System.out.println("elements: short_arc_blade=" + n1 + " saligia_blade=" + n2);
        }
        if (args.length == 0 || args[0].equals("flat")) {
            drawFlatAll();
            writeFlatModels();
            flatPreview();
            System.out.println("flat textures + models + preview written");
        }
        if (args.length == 0 || args[0].equals("render")) {
            new File(PREVIEW).mkdirs();
            render(MODELS + "/short_arc_blade.json", TEX + "/short_arc_blade_model.png", PREVIEW + "/short_arc_blade_render.png", 720);
            render(MODELS + "/short_arc_blade.json", TEX + "/short_arc_blade_model_charged.png", PREVIEW + "/short_arc_blade_charged_render.png", 720);
            int tw = 300, cols = 4, rows = 2;
            BufferedImage sheet = new BufferedImage(tw * cols, (tw + 30) * rows, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = sheet.createGraphics();
            g.setColor(new Color(0x24, 0x24, 0x28));
            g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
            g.dispose();
            for (int i = 0; i < 7; i++) {
                BufferedImage one = renderToImage(MODELS + "/saligia_blade.json", TEX + "/saligia_model_" + i + ".png", tw);
                Graphics2D gg = sheet.createGraphics();
                gg.drawImage(one, (i % cols) * tw, (i / cols) * (tw + 30), null);
                gg.setColor(Color.WHITE);
                gg.drawString("saligia " + i, (i % cols) * tw + 8, (i / cols) * (tw + 30) + tw + 18);
                gg.dispose();
            }
            ImageIO.write(sheet, "png", new File(PREVIEW + "/saligia_all_render.png"));
            System.out.println("previews written");
        }
    }

    // ---------------- textures ----------------

    static void generateTextures() throws Exception {
        save(draw(silver()), TEX + "/short_arc_blade_model.png");
        save(draw(charged()), TEX + "/short_arc_blade_model_charged.png");
        for (int i = 0; i < 7; i++) save(draw(sin(i)), TEX + "/saligia_model_" + i + ".png");
    }

    static BufferedImage draw(Pal p) {
        BufferedImage img = new BufferedImage(TEXSZ, TEXSZ, BufferedImage.TYPE_INT_ARGB);
        // 刀身：竖向中脊高光 + 两侧暗面 + 细划痕
        for (int y = 0; y < BLADE_SIDE[3]; y++) {
            for (int x = 0; x < BLADE_SIDE[2]; x++) {
                double ridge = 1.0 - Math.abs(x - 7.0) / 8.0;
                Color col = mix(p.metalD, p.metalL, Math.pow(Math.max(0, ridge), 1.4));
                if (x < 1 || x > 14) col = mix(col, p.spine, 0.55);
                if ((y * 7 + x * 3) % 29 == 0) col = mix(col, p.metalL, 0.50);
                img.setRGB(BLADE_SIDE[0] + x, BLADE_SIDE[1] + y, col.getRGB());
            }
        }
        // 刀背：暗金属 + 单像素高光
        for (int y = 0; y < SPINE[3]; y++) {
            for (int x = 0; x < SPINE[2]; x++) {
                Color col = mix(p.spine, p.metalD, x / 7.0 * 0.8);
                if (x == 1) col = mix(col, p.metalL, 0.55);
                img.setRGB(SPINE[0] + x, SPINE[1] + y, col.getRGB());
            }
        }
        // 刃口：亮银渐变
        for (int y = 0; y < EDGE[3]; y++) {
            for (int x = 0; x < EDGE[2]; x++) {
                double t = x / 7.0;
                Color col = mix(p.metalL, p.edge, t);
                if (x >= 6) col = p.edge;
                img.setRGB(EDGE[0] + x, EDGE[1] + y, col.getRGB());
            }
        }
        // 护手：暗底 + 斜向反光 + 金色包边
        for (int y = 0; y < GUARD[3]; y++) {
            for (int x = 0; x < GUARD[2]; x++) {
                Color col = p.guard;
                double sheen = Math.abs((x - y * 0.6) % 16 - 8) / 8.0;
                col = mix(col, p.trim, (1 - sheen) * 0.30);
                if (x < 2 || y < 2 || x > 29 || y > 29) col = p.trim;
                img.setRGB(GUARD[0] + x, GUARD[1] + y, col.getRGB());
            }
        }
        // 护手包边
        for (int y = 0; y < GUARD_TRIM[3]; y++) {
            for (int x = 0; x < GUARD_TRIM[2]; x++) {
                Color col = mix(p.trim, p.pommel, Math.abs(x - 7.5) / 8.0);
                if (y % 5 == 0) col = mix(col, p.edge, 0.35);
                img.setRGB(GUARD_TRIM[0] + x, GUARD_TRIM[1] + y, col.getRGB());
            }
        }
        // 缠绳：两种交替色调，斜纹
        wrap(img, GRIP, p.grip, p.grip2);
        wrap(img, GRIP2, p.grip2, p.grip);
        // 柄头：同心环
        for (int y = 0; y < POMMEL[3]; y++) {
            for (int x = 0; x < POMMEL[2]; x++) {
                double d = Math.hypot(x - 7.5, y - 7.5) / 8.0;
                Color col = mix(p.pommel, p.edge, Math.max(0, 0.75 - d));
                if (((int) (d * 8)) % 2 == 0) col = mix(col, p.spine, 0.25);
                img.setRGB(POMMEL[0] + x, POMMEL[1] + y, col.getRGB());
            }
        }
        fill(img, ACCENT, p.accent);
        for (int y = 0; y < RIVET[3]; y++) {
            for (int x = 0; x < RIVET[2]; x++) {
                double d = Math.hypot(x - 3.5, y - 3.5);
                Color col = d < 3.2 ? mix(p.trim, p.edge, d < 1.5 ? 0.8 : 0.2) : p.guard;
                img.setRGB(RIVET[0] + x, RIVET[1] + y, col.getRGB());
            }
        }
        fill(img, DARK, c(0x11, 0x11, 0x13));
        return img;
    }

    static void wrap(BufferedImage img, int[] r, Color base, Color alt) {
        for (int y = 0; y < r[3]; y++) {
            for (int x = 0; x < r[2]; x++) {
                Color col = base;
                if ((y + x / 3) % 4 == 0) col = alt;
                if (x == 0 || x == r[2] - 1) col = mix(col, Color.BLACK, 0.45);
                if (y % 8 == 0) col = mix(col, alt, 0.55);
                img.setRGB(r[0] + x, r[1] + y, col.getRGB());
            }
        }
    }

    static void fill(BufferedImage img, int[] r, Color c) {
        for (int y = 0; y < r[3]; y++)
            for (int x = 0; x < r[2]; x++)
                img.setRGB(r[0] + x, r[1] + y, c.getRGB());
    }

    static Color mix(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static void save(BufferedImage img, String path) throws Exception {
        ImageIO.write(img, "png", new File(path));
    }

    // ---------------- model ----------------

    static class El {
        double[] f, t;
        String n, s, e, w, u, d;
        El(double[] f, double[] t, String n, String s, String e, String w, String u, String d) {
            this.f = f; this.t = t; this.n = n; this.s = s; this.e = e; this.w = w; this.u = u; this.d = d;
        }
    }

    static String element(El el) {
        StringBuilder sb = new StringBuilder("    {\n");
        sb.append("      \"from\": [").append(f(el.f[0])).append(", ").append(f(el.f[1])).append(", ").append(f(el.f[2])).append("],\n");
        sb.append("      \"to\": [").append(f(el.t[0])).append(", ").append(f(el.t[1])).append(", ").append(f(el.t[2])).append("],\n");
        sb.append("      \"faces\": {\n");
        sb.append(face("north", el.n)).append(",\n");
        sb.append(face("east", el.e)).append(",\n");
        sb.append(face("south", el.s)).append(",\n");
        sb.append(face("west", el.w)).append(",\n");
        sb.append(face("up", el.u)).append(",\n");
        sb.append(face("down", el.d)).append("\n      }\n    }");
        return sb.toString();
    }

    static String face(String dir, String u) {
        return "        \"" + dir + "\": { \"uv\": " + u + ", \"texture\": \"#0\" }";
    }

    static List<El> buildBlade(boolean big) {
        List<El> els = new ArrayList<>();
        String side = uv(BLADE_SIDE), spine = uv(SPINE), edge = uv(EDGE), guard = uv(GUARD),
                trim = uv(GUARD_TRIM), grip = uv(GRIP), grip2 = uv(GRIP2), pommel = uv(POMMEL),
                accent = uv(ACCENT), rivet = uv(RIVET), dark = uv(DARK);

        double cx = 8.0;
        // 柄头：底座 + 中层 + 两侧环
        els.add(new El(new double[]{cx - 0.62, 0.0, 7.48}, new double[]{cx + 0.62, 0.26, 8.52}, pommel, pommel, trim, trim, trim, dark));
        els.add(new El(new double[]{cx - 0.42, 0.26, 7.62}, new double[]{cx + 0.42, 0.50, 8.38}, pommel, pommel, pommel, pommel, pommel, dark));
        els.add(new El(new double[]{cx - 0.86, 0.08, 7.74}, new double[]{cx - 0.60, 0.44, 8.26}, trim, trim, trim, trim, trim, dark));
        els.add(new El(new double[]{cx + 0.60, 0.08, 7.74}, new double[]{cx + 0.86, 0.44, 8.26}, trim, trim, trim, trim, trim, dark));

        // 握柄：6 段缠绳，深浅交替
        double gy0 = 0.50, seg = 0.62;
        for (int i = 0; i < 6; i++) {
            double y0 = gy0 + i * seg, y1 = y0 + seg - 0.03;
            String tex = (i % 2 == 0) ? grip : grip2;
            els.add(new El(new double[]{cx - 0.45, y0, 7.62}, new double[]{cx + 0.45, y1, 8.38},
                    tex, tex, tex, tex, dark, dark));
        }
        // 柄芯（填缝）
        els.add(new El(new double[]{cx - 0.50, 0.50, 7.72}, new double[]{cx + 0.50, 4.24, 8.28},
                grip, grip, grip, grip, dark, dark));

        // 护手：主板 + 包边层 + 两侧翼 + 颈圈
        els.add(new El(new double[]{6.35, 4.24, 7.24}, new double[]{9.65, 4.72, 8.76},
                guard, guard, trim, trim, guard, guard));
        els.add(new El(new double[]{6.15, 4.72, 7.38}, new double[]{9.85, 4.96, 8.62},
                trim, trim, trim, trim, guard, guard));
        els.add(new El(new double[]{5.55, 4.34, 7.24}, new double[]{6.35, 4.94, 8.76},
                guard, guard, trim, trim, guard, guard));
        els.add(new El(new double[]{9.65, 4.34, 7.24}, new double[]{10.45, 4.94, 8.76},
                guard, guard, trim, trim, guard, guard));
        els.add(new El(new double[]{cx - 0.78, 4.96, 7.40}, new double[]{cx + 0.78, 5.14, 8.60},
                trim, trim, trim, trim, trim, trim));
        // 铆钉 4 颗
        double[][] rivets = {{6.60, 4.38}, {9.40, 4.38}, {5.72, 4.56}, {10.28, 4.56}};
        for (double[] r : rivets) {
            els.add(new El(new double[]{r[0] - 0.15, r[1] - 0.15, 8.80}, new double[]{r[0] + 0.15, r[1] + 0.15, 8.94},
                    rivet, rivet, rivet, rivet, rivet, rivet));
        }

        // 刀身：8 段，逐渐收窄并向左弯，每段含主体 + 刀背条 + 刃口条
        double bw = big ? 1.62 : 1.46;
        double y = 5.12;
        double segH = big ? 1.18 : 1.16;
        int segs = 8;
        for (int i = 0; i < segs; i++) {
            double w = bw;
            double center = cx;
            double x0 = center - w / 2, x1 = center + w / 2;
            double y1 = y + segH + 0.02;
            els.add(new El(new double[]{x0, y, 7.70}, new double[]{x1, y1, 8.30},
                    side, side, edge, spine, side, side));
            els.add(new El(new double[]{x0 + 0.02, y, 7.78}, new double[]{x0 + 0.16, y1, 8.22},
                    spine, spine, spine, spine, spine, dark));
            els.add(new El(new double[]{x1 - 0.16, y, 7.74}, new double[]{x1 + 0.02, y1, 8.26},
                    edge, edge, edge, edge, edge, dark));
            y = y1;
        }
        // 刀尖：3 段收尖
        double[] tw = {big ? 0.95 : 0.88, big ? 0.62 : 0.58, big ? 0.30 : 0.28};
        for (int i = 0; i < 3; i++) {
            double w = tw[i];
            double center = cx - i * 0.02;
            double y1 = y + (16.0 - y) / (3 - i);
            els.add(new El(new double[]{center - w / 2, y, 7.74}, new double[]{center + w / 2, y1, 8.26},
                    side, side, edge, spine, side, side));
            els.add(new El(new double[]{center - w / 2 + 0.02, y, 7.80}, new double[]{center - w / 2 + 0.14, y1, 8.20},
                    spine, spine, spine, spine, spine, dark));
            y = y1;
        }
        return els;
    }

    static int writeModel(String path, String texture, String particle, boolean big) throws Exception {
        List<El> els = buildBlade(big);
        StringBuilder sb = new StringBuilder();
        sb.append("{\n  \"parent\": \"minecraft:item/handheld\",\n  \"textures\": {\n");
        sb.append("    \"0\": \"universalscroll:item/").append(texture).append("\",\n");
        sb.append("    \"particle\": \"universalscroll:item/").append(particle).append("\"\n  },\n  \"elements\": [\n");
        int n = els.size();
        for (int i = 0; i < n; i++) {
            sb.append(element(els.get(i)));
            sb.append(i == n - 1 ? "\n" : ",\n");
        }
        sb.append("  ]");
        if (!big) {
            sb.append(",\n  \"overrides\": [\n");
            sb.append("    { \"predicate\": { \"universalscroll:charging\": 0.55 }, \"model\": \"universalscroll:item/short_arc_blade_charged\" }\n");
            sb.append("  ]");
        }
        sb.append("\n}\n");
        Files.write(new File(path).toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        return n;
    }

    // ---------------- 2D 物品贴图 ----------------

    static final int FLAT = 64;

    static void drawFlatAll() throws Exception {
        save(drawFlat(silver(), false, false), TEX + "/short_arc_blade.png");
        save(drawFlat(charged(), true, false), TEX + "/short_arc_blade_charged.png");
        for (int i = 0; i < 7; i++) save(drawFlat(sin(i), false, true), TEX + "/saligia_" + i + ".png");
    }

    /** 斜向 64x64 像素画：柄在左下、刃尖在右上。 */
    static BufferedImage drawFlat(Pal p, boolean glow, boolean runes) {
        BufferedImage img = new BufferedImage(FLAT, FLAT, BufferedImage.TYPE_INT_ARGB);
        double px = 10, py = 54, tx = 54, ty = 10;
        double vx = tx - px, vy = ty - py;
        double len = Math.hypot(vx, vy);
        double ux = vx / len, uy = vy / len;
        double nx = uy, ny = -ux;

        for (int y = 0; y < FLAT; y++) {
            for (int x = 0; x < FLAT; x++) {
                double wx = x - px, wy = y - py;
                double t = (wx * ux + wy * uy) / len;
                double d = wx * nx + wy * ny;
                Color col = null;

                if (t < 0.05) {
                    double r = Math.hypot((t - 0.02) * len, d);
                    if (r < 3.0) col = mix(p.pommel, p.edge, r < 1.4 ? 0.85 : 0.15);
                } else if (t < 0.33) {
                    if (Math.abs(d) < 2.6) {
                        int band = (int) ((t * 200) / 5);
                        col = (band % 2 == 0) ? p.grip : p.grip2;
                        if (Math.abs(d) > 2.0) col = mix(col, Color.BLACK, 0.45);
                    }
                } else if (t < 0.398) {
                    // 护手：横向圆盘，包边 + 两颗铆钉
                    double along = (t - 0.355) * len;
                    double rad = Math.hypot(along, d);
                    if (rad < 7.2) {
                        col = p.guard;
                        if (rad > 5.9) col = p.trim;
                        if (Math.abs(d) > 1.0 && Math.abs(d) < 2.2) col = mix(p.guard, p.trim, 0.45);
                        if (Math.abs(Math.abs(d) - 6.9) < 0.8 && Math.abs(along) < 1.2) col = p.edge;
                    }
                } else {
                    double k = (t - 0.398) / 0.602;
                    double hw = k < 0.72 ? 3.2 : 3.2 * (1 - (k - 0.72) / 0.28) + 0.55;
                    if (Math.abs(d) <= hw) {
                        double ad = Math.abs(d);
                        if (ad < 1.5) col = p.metalL;
                        else if (d > hw - 0.9) col = glow ? p.edge : mix(p.metalD, p.edge, 0.8);
                        else if (d < -(hw - 0.9)) col = p.spine;
                        else col = p.metalD;
                        if (runes && ad < hw * 0.55) {
                            int along = (int) (t * 240);
                            if (along % 11 < 2) col = mix(col, p.spine, 0.6);
                        }
                        if (glow) {
                            int along = (int) (t * 240);
                            if (along % 19 < 2 && ad < 1.0) col = p.pommel;
                            if (d > hw - 1.0) col = p.edge;
                        }
                    }
                }
                if (col != null) img.setRGB(x, y, col.getRGB());
            }
        }
        // 描边：贴图边缘压暗一格，保证在物品栏里有轮廓
        BufferedImage out = new BufferedImage(FLAT, FLAT, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < FLAT; y++) {
            for (int x = 0; x < FLAT; x++) {
                int argb = img.getRGB(x, y);
                if ((argb >>> 24) != 0) {
                    boolean border = x == 0 || y == 0 || x == FLAT - 1 || y == FLAT - 1
                            || (img.getRGB(x - 1, y) >>> 24) == 0 || (img.getRGB(x + 1, y) >>> 24) == 0
                            || (img.getRGB(x, y - 1) >>> 24) == 0 || (img.getRGB(x, y + 1) >>> 24) == 0;
                    Color c = new Color(argb, true);
                    out.setRGB(x, y, (border ? mix(c, new Color(0x14, 0x14, 0x18), 0.55) : c).getRGB());
                }
            }
        }
        return out;
    }

    static void writeFlatModels() throws Exception {
        String base = "{\n  \"parent\": \"minecraft:item/handheld\",\n  \"textures\": {\n    \"layer0\": \"universalscroll:item/%s\"\n  }%s\n}\n";
        File f1 = new File(MODELS + "/short_arc_blade.json");
        Files.write(f1.toPath(), String.format(Locale.ROOT, base, "short_arc_blade",
                ",\n  \"overrides\": [\n    { \"predicate\": { \"universalscroll:charging\": 0.55 }, \"model\": \"universalscroll:item/short_arc_blade_charged\" }\n  ]")
                .getBytes(StandardCharsets.UTF_8));
        Files.write(new File(MODELS + "/short_arc_blade_charged.json").toPath(),
                String.format(Locale.ROOT, base, "short_arc_blade_charged", "").getBytes(StandardCharsets.UTF_8));
        for (int i = 0; i < 7; i++) {
            Files.write(new File(MODELS + "/saligia_" + i + ".json").toPath(),
                    String.format(Locale.ROOT, base, "saligia_" + i, "").getBytes(StandardCharsets.UTF_8));
        }
        // 3D 版本不再被引用，移除以免混淆
        new File(MODELS + "/saligia_blade.json").delete();
    }

    static void flatPreview() throws Exception {
        new File(PREVIEW).mkdirs();
        String[] names = {"short_arc_blade", "short_arc_blade_charged", "saligia_0", "saligia_1", "saligia_2",
                "saligia_3", "saligia_4", "saligia_5", "saligia_6"};
        int cell = 320, cols = 3, rows = 3;
        BufferedImage sheet = new BufferedImage(cell * cols, (cell + 24) * rows, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x24, 0x24, 0x28));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int i = 0; i < names.length; i++) {
            BufferedImage t = ImageIO.read(new File(TEX + "/" + names[i] + ".png"));
            int cx = (i % cols) * cell, cy = (i / cols) * (cell + 24);
            g.drawImage(t, cx + 8, cy + 8, cell - 16, cell - 16, null);
            g.setColor(Color.WHITE);
            g.drawString(names[i] + "  " + t.getWidth() + "x" + t.getHeight(), cx + 10, cy + cell + 12);
        }
        g.dispose();
        ImageIO.write(sheet, "png", new File(PREVIEW + "/flat_items_sheet.png"));
        System.out.println("flat sheet: " + PREVIEW + "/flat_items_sheet.png");
    }

    // ---------------- offline renderer ----------------

    static final Pattern EL = Pattern.compile(
            "\"from\": \\[([-\\d.]+), ([-\\d.]+), ([-\\d.]+)\\],\\s*\"to\": \\[([-\\d.]+), ([-\\d.]+), ([-\\d.]+)\\],\\s*\"faces\": \\{(.*?)\\}\\s*\\}",
            Pattern.DOTALL);
    static final Pattern FA = Pattern.compile(
            "\"(north|south|east|west|up|down)\": \\{ \"uv\": \\[([-\\d.]+), ([-\\d.]+), ([-\\d.]+), ([-\\d.]+)\\]");

    record Face(double depth, double ax, double ay, double bx, double by, double cx, double cy,
                double u0, double v0, double u1, double v1) {}

    static void render(String model, String texture, String out, int size) throws Exception {
        BufferedImage img = renderToImage(model, texture, size);
        ImageIO.write(img, "png", new File(out));
        System.out.println("preview " + out + " coverage=" + String.format(Locale.ROOT, "%.2f", coverage(img)) + "%");
    }

    static double coverage(BufferedImage img) {
        int bg = new Color(0x2A, 0x2A, 0x2E).getRGB();
        int hit = 0;
        for (int y = 0; y < img.getHeight(); y++)
            for (int x = 0; x < img.getWidth(); x++)
                if (img.getRGB(x, y) != bg) hit++;
        return 100.0 * hit / (img.getWidth() * img.getHeight());
    }

    static BufferedImage renderToImage(String model, String texture, int size) throws Exception {
        String json = Files.readString(new File(model).toPath(), StandardCharsets.UTF_8);
        BufferedImage tex = ImageIO.read(new File(texture));
        BufferedImage canvas = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setColor(new Color(0x2A, 0x2A, 0x2E));
        g.fillRect(0, 0, size, size);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        record Quad(double[][] p, double[] uv, String dir) {}
        List<Quad> quads = new ArrayList<>();
        double minX = 1e9, maxX = -1e9, minY = 1e9, maxY = -1e9;
        Matcher m = EL.matcher(json);
        while (m.find()) {
            double x0 = Double.parseDouble(m.group(1)), y0 = Double.parseDouble(m.group(2)), z0 = Double.parseDouble(m.group(3));
            double x1 = Double.parseDouble(m.group(4)), y1 = Double.parseDouble(m.group(5)), z1 = Double.parseDouble(m.group(6));
            Matcher fm = FA.matcher(m.group(7));
            while (fm.find()) {
                String dir = fm.group(1);
                double[] uvv = {Double.parseDouble(fm.group(2)), Double.parseDouble(fm.group(3)),
                        Double.parseDouble(fm.group(4)), Double.parseDouble(fm.group(5))};
                double[] normal = switch (dir) {
                    case "north" -> new double[]{0, 0, -1};
                    case "south" -> new double[]{0, 0, 1};
                    case "east" -> new double[]{1, 0, 0};
                    case "west" -> new double[]{-1, 0, 0};
                    case "up" -> new double[]{0, 1, 0};
                    default -> new double[]{0, -1, 0};
                };
                // 视线方向 (0.45, 0.38, 1)：仅保留朝向观察者的面
                double dot = normal[0] * 0.45 + normal[1] * 0.38 + normal[2] * 1.0;
                if (dot <= 0.001) continue;
                double[][] quad = switch (dir) {
                    case "north" -> new double[][]{{x0, y1, z0}, {x1, y1, z0}, {x0, y0, z0}};
                    case "south" -> new double[][]{{x1, y1, z1}, {x0, y1, z1}, {x1, y0, z1}};
                    case "east" -> new double[][]{{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z1}};
                    case "west" -> new double[][]{{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z0}};
                    case "up" -> new double[][]{{x0, y1, z0}, {x1, y1, z0}, {x0, y1, z1}};
                    default -> new double[][]{{x0, y0, z1}, {x1, y0, z1}, {x0, y0, z0}};
                };
                for (double[] v : quad) {
                    double[] s = shear(v);
                    minX = Math.min(minX, s[0]); maxX = Math.max(maxX, s[0]);
                    minY = Math.min(minY, s[1]); maxY = Math.max(maxY, s[1]);
                }
                quads.add(new Quad(quad, uvv, dir));
            }
        }
        double margin = size * 0.05;
        double sc = Math.min((size - 2 * margin) / Math.max(0.001, maxX - minX),
                (size - 2 * margin) / Math.max(0.001, maxY - minY));
        double ox = margin - minX * sc, oy = margin - minY * sc;

        List<Face> faces = new ArrayList<>();
        for (Quad q : quads) {
            double[][] s = new double[3][2];
            double depth = 0;
            for (int k = 0; k < 3; k++) {
                double[] p = shear(q.p[k]);
                s[k][0] = ox + p[0] * sc;
                s[k][1] = oy + p[1] * sc;
                depth += q.p[k][2] + 0.45 * q.p[k][1] + 0.25 * q.p[k][0];
            }
            faces.add(new Face(depth, s[0][0], s[0][1], s[1][0], s[1][1], s[2][0], s[2][1],
                    q.uv[0], q.uv[1], q.uv[2], q.uv[3]));
        }
        faces.sort(Comparator.comparingDouble(Face::depth));

        double k = tex.getWidth() / 16.0;
        for (Face fc : faces) {
            int px0 = (int) Math.round(fc.u0 * k), py0 = (int) Math.round(fc.v0 * k);
            int px1 = (int) Math.round(fc.u1 * k), py1 = (int) Math.round(fc.v1 * k);
            px0 = Math.max(0, Math.min(tex.getWidth(), px0));
            py0 = Math.max(0, Math.min(tex.getHeight(), py0));
            px1 = Math.max(0, Math.min(tex.getWidth(), px1));
            py1 = Math.max(0, Math.min(tex.getHeight(), py1));
            if (px1 <= px0 || py1 <= py0) continue;
            BufferedImage sub = tex.getSubimage(px0, py0, px1 - px0, py1 - py0);
            double sx = fc.bx - fc.ax, sy = fc.by - fc.ay;
            double tx = fc.cx - fc.ax, ty = fc.cy - fc.ay;
            AffineTransform at = new AffineTransform(
                    sx / sub.getWidth(), sy / sub.getWidth(), tx / sub.getHeight(),
                    ty / sub.getHeight(), fc.ax, fc.ay);
            g.drawImage(sub, at, null);
        }
        g.dispose();
        return canvas;
    }

    static double[] shear(double[] v) {
        return new double[]{v[0] + 0.45 * v[2], (16.0 - v[1]) + 0.38 * v[2]};
    }
}
