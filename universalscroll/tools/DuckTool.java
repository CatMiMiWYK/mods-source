import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 小黄鸭头饰素材生成器：
 *  1) 16x16 物品图标；
 *  2) 64x64 头饰模型贴图（UV 区域与 SakuraRibbonModel 的 texOffs 一一对应）；
 *  3) 离线预览：物品图标放大 + 贴图 UV + 等轴测模型示意。
 */
public final class DuckTool {

    static final String ROOT = "D:/mod移植/2026-11-13/addons/universalscroll/src/main/resources/assets/universalscroll";
    static final String TEX_ITEM = ROOT + "/textures/item";
    static final String TEX_ARMOR = ROOT + "/textures/models/armor";
    static final String PREVIEW = "D:/mod移植/2026-11-13/addons/universalscroll/art/preview";

    static final int OUTLINE = 0x8A6A14;
    static final int BODY = 0xF7D64B;
    static final int BODY_DARK = 0xD8B337;
    static final int BODY_LIGHT = 0xFFF3AE;
    static final int BEAK = 0xF08C1E;
    static final int BEAK_LIGHT = 0xFFA53A;
    static final int BEAK_DARK = 0xC06A12;
    static final int EYE = 0x232331;

    static final Map<Character, Integer> PAL = Map.of(
            'K', OUTLINE,
            'Y', BODY,
            'y', BODY_DARK,
            'W', BODY_LIGHT,
            'O', BEAK,
            'E', EYE);

    /** 正面朝向的小黄鸭：头顶呆毛、两点黑眼、橙色鸭嘴、浅色胸口、底部暗一档。 */
    static final String[] ICON_ROWS = {
            ".......WW.......",
            "......KKKK......",
            ".....KYYYYK.....",
            "....KYYYYYYK....",
            "....KYEYYEYK....",
            "....KYOOOOYK....",
            ".....KYYYYK.....",
            "....KKYYYYKK....",
            "...KYYYYYYYYK...",
            "..KYYYYYYYYYYK..",
            "..KYYWWYYYYYYK..",
            "..KYYWWYYYYYYK..",
            "..KYYYYYYYYYYK..",
            "..KYYYYYYYYYYK..",
            "...KyyyyyyyyK...",
            "....KKKKKKKK...."
    };

    public static void main(String[] args) throws Exception {
        new File(TEX_ITEM).mkdirs();
        new File(TEX_ARMOR).mkdirs();
        new File(PREVIEW).mkdirs();

        BufferedImage icon = icon();
        save(icon, TEX_ITEM + "/sakura_ribbon.png");
        BufferedImage texture = modelTexture();
        save(texture, TEX_ARMOR + "/sakura_ribbon.png");
        preview(icon, texture);
        System.out.println("duck done");
    }

    // ---------------- 16x16 物品图标 ----------------

    static BufferedImage icon() {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < ICON_ROWS.length; y++) {
            String row = ICON_ROWS[y];
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (c == '.') {
                    continue;
                }
                Integer rgb = PAL.get(c);
                if (rgb == null) {
                    throw new IllegalArgumentException("unknown color '" + c + "' at " + x + "," + y);
                }
                img.setRGB(x, y, 0xFF000000 | rgb);
            }
        }
        return img;
    }

    // ---------------- 64x64 模型贴图 ----------------

    /**
     * UV 布局（与模型 texOffs 对应）：
     * 0,0  鸭身 24x8    26,0 鸭头 20x10   48,0 尾巴 8x4    48,6 呆毛 8x4
     * 0,14 左翅 8x6     10,14 右翅 8x6    22,14 鸭嘴 10x3  48,14 / 54,14 眼睛 4x2
     * 上方亮、中部本色、下方压暗，模型便自然有两块明暗面。
     */
    static BufferedImage modelTexture() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(BODY_LIGHT));
        g.fillRect(0, 0, 64, 5);
        g.setColor(new Color(BODY));
        g.fillRect(0, 5, 64, 5);
        g.setColor(new Color(BODY_DARK));
        g.fillRect(0, 10, 64, 11);

        // 鸭嘴（纯橙，带一层亮顶与暗底）
        g.setColor(new Color(BEAK));
        g.fillRect(20, 12, 16, 8);
        g.setColor(new Color(BEAK_LIGHT));
        g.fillRect(20, 12, 16, 2);
        g.setColor(new Color(BEAK_DARK));
        g.fillRect(20, 19, 16, 1);

        // 眼睛（纯黑块）
        g.setColor(new Color(EYE));
        g.fillRect(46, 12, 14, 8);
        g.dispose();
        return img;
    }

    // ---------------- 预览 ----------------

    static void preview(BufferedImage icon, BufferedImage texture) throws Exception {
        int w = 1360, h = 660;
        BufferedImage canvas = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x14161E));
        g.fillRect(0, 0, w, h);

        Font title = new Font("Microsoft YaHei", Font.BOLD, 22);
        Font label = new Font("Microsoft YaHei", Font.PLAIN, 15);

        g.setFont(title);
        g.setColor(new Color(0xF2E6C8));
        g.drawString("小黄鸭头饰 · 素材预览", 32, 46);

        // 物品图标
        g.setFont(label);
        g.setColor(new Color(0xBFB49A));
        g.drawString("物品图标 16×16 → 放大 16×", 32, 92);
        g.drawImage(icon, 32, 104, 256, 256, null);
        g.setColor(new Color(0x3A3F4C));
        g.drawRect(32, 104, 256, 256);

        // 模型贴图
        g.setColor(new Color(0xBFB49A));
        g.drawString("模型贴图 64×64 → 放大 6×（UV 已排布）", 320, 92);
        g.drawImage(texture, 320, 104, 384, 384, null);
        g.setColor(new Color(0x3A3F4C));
        g.drawRect(320, 104, 384, 384);
        // UV 网格
        g.setColor(new Color(0x2E3340));
        for (int i = 1; i < 64; i++) {
            int x = 320 + i * 6;
            int y = 104 + i * 6;
            g.drawLine(x, 104, x, 104 + 384);
            g.drawLine(320, y, 320 + 384, y);
        }
        g.setColor(new Color(0x6E7688));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("鸭身 0,0", 322, 500);
        g.drawString("鸭头 26,0", 470, 500);
        g.drawString("鸭嘴/眼睛 22,14 起", 322, 518);

        // 等轴测模型
        g.setFont(label);
        g.setColor(new Color(0xBFB49A));
        g.drawString("模型预览（等轴测，含朝向示意）", 748, 92);
        drawDuck(g, 1010, 460, 18.0D);

        g.setColor(new Color(0x8E8778));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("黄色鸭身 + 橙色鸭嘴 + 两点黑眼 + 头顶呆毛，蹲在头顶跟随头部朝向。", 748, 620);
        g.drawString("注册 id 仍为 sakura_ribbon；生命恢复与戴上语音保持不变。", 748, 640);

        g.dispose();
        ImageIO.write(canvas, "png", new File(PREVIEW + "/duck_preview.png"));

        BufferedImage big = new BufferedImage(520, 520, BufferedImage.TYPE_INT_RGB);
        Graphics2D bg = big.createGraphics();
        bg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        bg.setColor(new Color(0x14161E));
        bg.fillRect(0, 0, 520, 520);
        drawDuck(bg, 260, 380, 34.0D);
        bg.dispose();
        ImageIO.write(big, "png", new File(PREVIEW + "/duck_model_preview.png"));
    }

    // ---------------- 等轴测方块渲染 ----------------

    static final class Box {
        final double x, y, z;
        final int w, h, d, rgb;

        Box(double x, double y, double z, int w, int h, int d, int rgb) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
            this.rgb = rgb;
        }
    }

    static final class Face {
        double near;
        final int[] xs = new int[4];
        final int[] ys = new int[4];
        Color color;

        void draw(Graphics2D g) {
            Polygon p = new Polygon(xs, ys, 4);
            g.setColor(color);
            g.fillPolygon(p);
            g.setColor(color.darker());
            g.drawPolygon(p);
        }
    }

    static void drawDuck(Graphics2D g, double ox, double oy, double scale) {
        List<Box> boxes = new ArrayList<>();
        boxes.add(new Box(-3.5, -3.0, -2.5, 7, 3, 5, BODY));         // 鸭身
        boxes.add(new Box(-2.5, -6.4, -2.6, 5, 4, 5, BODY));         // 鸭头
        boxes.add(new Box(-1.0, -3.0, 2.2, 2, 2, 2, BODY_DARK));     // 尾巴
        boxes.add(new Box(-1.0, -7.4, -1.1, 2, 2, 2, BODY_LIGHT));   // 呆毛
        boxes.add(new Box(-4.4, -3.0, -1.5, 1, 3, 3, BODY_DARK));    // 左翅
        boxes.add(new Box(3.4, -3.0, -1.5, 1, 3, 3, BODY_DARK));     // 右翅
        boxes.add(new Box(-1.5, -4.8, -4.0, 3, 1, 2, BEAK));         // 鸭嘴
        boxes.add(new Box(-1.6, -5.9, -3.0, 1, 1, 1, EYE));          // 左眼
        boxes.add(new Box(0.6, -5.9, -3.0, 1, 1, 1, EYE));           // 右眼

        double yaw = 0.30D, pitch = 0.16D;
        double cy = Math.cos(yaw), sy = Math.sin(yaw);
        double cp = Math.cos(pitch), sp = Math.sin(pitch);

        List<Face> faces = new ArrayList<>();
        for (Box b : boxes) {
            double x0 = b.x, x1 = b.x + b.w;
            double y0 = b.y, y1 = b.y + b.h;
            double z0 = b.z, z1 = b.z + b.d;
            // top / bottom / front / back / left / right
            addFace(faces, b.rgb, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0,
                    cy, sy, cp, sp, scale, ox, oy);
            addFace(faces, b.rgb, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0,
                    cy, sy, cp, sp, scale, ox, oy);
            addFace(faces, b.rgb, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, 0, 0, -1,
                    cy, sy, cp, sp, scale, ox, oy);
            addFace(faces, b.rgb, x1, y0, z1, x1, y1, z1, x0, y1, z1, x0, y0, z1, 0, 0, 1,
                    cy, sy, cp, sp, scale, ox, oy);
            addFace(faces, b.rgb, x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0, -1, 0, 0,
                    cy, sy, cp, sp, scale, ox, oy);
            addFace(faces, b.rgb, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, 1, 0, 0,
                    cy, sy, cp, sp, scale, ox, oy);
        }
        faces.sort(Comparator.comparingDouble((Face f) -> f.near).reversed());
        for (Face f : faces) {
            f.draw(g);
        }
    }

    static void addFace(List<Face> out, int rgb,
                        double ax, double ay, double az, double bx, double by, double bz,
                        double cx, double cy2, double cz, double dx, double dy, double dz,
                        double nx, double ny, double nz,
                        double cy, double sy, double cp, double sp,
                        double scale, double ox, double oy) {
        // 法线转到视图空间；相机在上方偏前，可见面满足 dot(n, (0, sinP, -cosP)) > 0
        double n1x = nx * cy + nz * sy;
        double n1z = -nx * sy + nz * cy;
        double n1y = -ny;
        double facing = n1y * sp - n1z * cp;
        if (facing <= 0.0D) {
            return;
        }
        // 光照：左上前方
        double lx = -0.42D, ly = 0.76D, lz = -0.50D;
        double dot = Math.max(0.0D, n1x * lx + n1y * ly + n1z * lz);
        double k = 0.50D + 0.50D * dot;

        Face f = new Face();
        double[] p1 = project(ax, ay, az, cy, sy, cp, sp, scale, ox, oy);
        double[] p2 = project(bx, by, bz, cy, sy, cp, sp, scale, ox, oy);
        double[] p3 = project(cx, cy2, cz, cy, sy, cp, sp, scale, ox, oy);
        double[] p4 = project(dx, dy, dz, cy, sy, cp, sp, scale, ox, oy);
        f.xs[0] = (int) Math.round(p1[0]);
        f.ys[0] = (int) Math.round(p1[1]);
        f.xs[1] = (int) Math.round(p2[0]);
        f.ys[1] = (int) Math.round(p2[1]);
        f.xs[2] = (int) Math.round(p3[0]);
        f.ys[2] = (int) Math.round(p3[1]);
        f.xs[3] = (int) Math.round(p4[0]);
        f.ys[3] = (int) Math.round(p4[1]);
        // 深度：越大越远，先画远处
        f.near = (p1[2] + p2[2] + p3[2] + p4[2]) / 4.0D;
        f.color = shade(rgb, k);
        out.add(f);
    }

    static double[] project(double px, double py, double pz,
                            double cy, double sy, double cp, double sp,
                            double scale, double ox, double oy) {
        double X = px, Y = -py, Z = pz;
        double x1 = X * cy + Z * sy;
        double z1 = -X * sy + Z * cy;
        double screenY = Y * cp + z1 * sp;
        double depth = -Y * sp + z1 * cp;
        return new double[]{ox + x1 * scale, oy - screenY * scale, depth};
    }

    static Color shade(int rgb, double k) {
        int r = Math.min(255, (int) (((rgb >> 16) & 0xFF) * k));
        int gg = Math.min(255, (int) (((rgb >> 8) & 0xFF) * k));
        int b = Math.min(255, (int) ((rgb & 0xFF) * k));
        return new Color(r, gg, b);
    }

    static void save(BufferedImage img, String path) throws Exception {
        ImageIO.write(img, "png", new File(path));
    }
}
