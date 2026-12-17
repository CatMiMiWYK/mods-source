import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * 草书字墙素材生成器。
 * <p>
 * 产出：
 *   textures/particle/ink_cursive.png   1024x1024 / 8x8 格 / 每格 128px
 *   particles/ink_cursive.json          粒子图集声明
 *   particle/calligraphy_order.txt      字形顺序（与图集一一对应）
 *   art/preview/calligraphy_wall_preview.png  字墙效果示意图
 */
public final class CalligraphyTool {

    static final String RES = "D:/mod移植/2026-11-13/addons/universalscroll/src/main/resources/assets/universalscroll";
    static final String PREVIEW = "D:/mod移植/2026-11-13/addons/universalscroll/art/preview";

    static final int CELL = 128;
    static final int GRID = 8;
    static final int ATLAS = CELL * GRID;

    static final String POEM =
            "大雨落幽燕，白浪滔天，秦皇岛外打鱼船。一片汪洋都不见，知向谁边？"
                    + "往事越千年，魏武挥鞭，东临碣石有遗篇。萧瑟秋风今又是，换了人间。";

    public static void main(String[] args) throws Exception {
        new File(RES + "/textures/particle").mkdirs();
        new File(RES + "/particles").mkdirs();
        new File(RES + "/particle").mkdirs();
        new File(PREVIEW).mkdirs();

        String order = buildOrder();
        BufferedImage atlas = drawAtlas(order);
        ImageIO.write(atlas, "png", new File(RES + "/textures/particle/ink_cursive.png"));
        Files.writeString(new File(RES + "/particle/calligraphy_order.txt").toPath(), order,
                StandardCharsets.UTF_8);
        Files.writeString(new File(RES + "/particles/ink_wall.json").toPath(),
                "{\n  \"textures\": [\n    \"universalscroll:particle/ink_cursive\"\n  ]\n}\n",
                StandardCharsets.UTF_8);

        preview(atlas, order);
        System.out.println("calligraphy glyphs = " + order.length());
    }

    static String buildOrder() {
        LinkedHashSet<Character> set = new LinkedHashSet<>();
        for (char c : POEM.toCharArray()) {
            if (c != '，' && c != '。' && c != '？' && c != '！') {
                set.add(c);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (char c : set) {
            sb.append(c);
        }
        return sb.toString();
    }

    static Font pickFont() {
        String[] names = {"华文行楷", "STXingkai", "方正舒体", "FZShuTi", "华文隶书", "KaiTi", "SimSun"};
        for (String name : names) {
            Font f = new Font(name, Font.PLAIN, 100);
            if (f.getFamily().equalsIgnoreCase(name) || f.getFontName().contains(name)) {
                return f;
            }
        }
        return new Font("KaiTi", Font.PLAIN, 100);
    }

    static BufferedImage drawAtlas(String order) {
        BufferedImage img = new BufferedImage(ATLAS, ATLAS, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Font base = pickFont();
        FontRenderContext frc = new FontRenderContext(null, true, true);
        Random rnd = new Random(20261115L);

        for (int i = 0; i < order.length() && i < GRID * GRID; i++) {
            int col = i % GRID, row = i / GRID;
            double cx = col * CELL + CELL / 2.0;
            double cy = row * CELL + CELL / 2.0;

            // 每字随机大小与倾斜，制造参差感
            float scale = 0.92F + rnd.nextFloat() * 0.14F;
            Font font = base.deriveFont(CellFontSize() * scale);
            GlyphVector gv = font.createGlyphVector(frc, String.valueOf(order.charAt(i)));
            Shape shape = gv.getOutline();
            Rectangle2D b = shape.getBounds2D();
            AffineTransform tx = new AffineTransform();
            tx.translate(cx, cy);
            tx.rotate((rnd.nextDouble() - 0.5) * 0.12);
            tx.translate(-b.getCenterX(), -b.getCenterY());
            Shape placed = tx.createTransformedShape(shape);

            float alpha = 0.62F + rnd.nextFloat() * 0.38F;
            // 墨色：暖白到浅金，靠粒子颜色再做浓淡
            int lum = 226 + rnd.nextInt(26);
            g.setColor(new Color(lum, lum - 10, lum - 34, (int) (alpha * 255)));
            g.fill(placed);
            // 细描边让笔画在夜色里更立得住
            g.setStroke(new BasicStroke(1.6F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(24, 26, 34, (int) (alpha * 200)));
            g.draw(placed);
        }
        g.dispose();
        return img;
    }

    static float CellFontSize() {
        return CELL - 14.0F;
    }

    // ---------------- 预览 ----------------

    static void preview(BufferedImage atlas, String order) throws Exception {
        int w = 1440, h = 760;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        // 夜空 + 远处地形（保证能看见地面）
        GradientPaint sky = new GradientPaint(0, 0, new Color(0x070910), 0, h, new Color(0x151A24));
        g.setPaint(sky);
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(0x1E2632));
        g.fillRect(0, 640, w, 120);
        // 远处地形剪影，证明背景不会被糊死
        Polygon hill = new Polygon(
                new int[]{0, 120, 260, 420, 600, 780, 980, 1160, 1320, 1440},
                new int[]{700, 664, 706, 652, 700, 660, 704, 668, 700, 672}, 10);
        g.setColor(new Color(0x2A3444));
        g.fillPolygon(hill);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        g.setColor(new Color(0xF2E6C8));
        g.drawString("草书字墙 · 环绕效果示意（左右两侧 + 身后）", 36, 46);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g.setColor(new Color(0x9A917E));
        g.drawString("每格 128px 行楷/舒体，粒子按弧线排布，越远越小越淡；前方是楷书手稿", 36, 70);

        double px = 720, py = 660;
        double s = 11.0;               // 像素/格

        // 字墙：左右各 5 列，向后包成弧形
        Random rnd = new Random(7L);
        for (int side = -1; side <= 1; side += 2) {
            for (int c = 0; c < 5; c++) {
                double theta = 0.78 + c * 0.21;
                double radius = 11.5 + c * 1.2;
                double bx = px + side * Math.sin(theta) * radius * s;
                double by = py - Math.cos(theta) * radius * s;
                for (int r = 0; r < 9; r++) {
                    int pick = Math.floorMod(r * 7 + c * 5 + (side > 0 ? 0 : 3), order.length());
                    int idx = order.indexOf(order.charAt(pick));
                    float size = (float) ((2.6 + (r % 3) * 0.5 + (c % 2) * 0.35) * s);
                    double x = bx + (r % 2 == 0 ? 0.55 : -0.55) * s * side;
                    double y = by - (2.0 + r * 2.9 + (c % 2) * 0.45) * s + 9 * s;
                    drawGlyph(g, atlas, idx, x, y, size, 0.55F + 0.45F * (1.0F - c / 6.0F));
                }
                // 远层小字
                for (int r = 0; r < 4; r++) {
                    int pick = Math.floorMod(r * 11 + c * 3 + 7, order.length());
                    int idx = order.indexOf(order.charAt(pick));
                    drawGlyph(g, atlas, idx, bx * 0.55 + px * 0.45, by - (4.0 + r * 5.2) * s + 9 * s,
                            1.7F * (float) s, 0.28F);
                }
            }
        }

        // 内环星火
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12.0;
            double rr = 5.4 * s;
            g.setColor(i % 3 == 0 ? new Color(0xF2C24A) : new Color(0xE0342A));
            int d = i % 3 == 0 ? 6 : 4;
            g.fillOval((int) (px + Math.cos(a) * rr - d / 2), (int) (py - 4 - Math.sin(a) * rr * 0.32 - d / 2), d, d);
        }

        // 玩家
        g.setColor(new Color(0x0B0D12, false));
        g.setColor(new Color(12, 14, 20, 220));
        g.fillRoundRect((int) px - 12, (int) py - 58, 24, 58, 8, 8);
        g.setColor(new Color(0xD8E0EA));
        g.fillOval((int) px - 9, (int) py - 74, 18, 18);

        // 前方楷书手稿（示意）
        double fx = px, fy = py - 34 * s;
        g.setColor(new Color(0x3B4252));
        g.fillRect((int) (fx - 19 * s * 0.55), (int) (fy - 22 * s * 0.35), (int) (38 * s * 0.55), (int) (22 * s * 0.35));
        g.setFont(new Font("KaiTi", Font.PLAIN, 15));
        g.setColor(new Color(0xFFF2DF));
        g.drawString("浪淘沙 · 北戴河（楷书手稿，字墙之后出现）",
                (int) (fx - 19 * s * 0.55) + 8, (int) (fy - 22 * s * 0.35) + 20);

        g.setColor(new Color(0x6E7688));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("半径 11~17 格，每侧 5 列 × 9 行，字 2.6~4.3 格", 40, 720);

        g.dispose();
        ImageIO.write(img, "png", new File(PREVIEW + "/calligraphy_wall_preview.png"));
    }

    static void drawGlyph(Graphics2D g, BufferedImage atlas, int idx, double x, double y,
                          float size, float alpha) {
        if (idx < 0) {
            return;
        }
        int col = idx % GRID, row = idx / GRID;
        BufferedImage sub = atlas.getSubimage(col * CELL, row * CELL, CELL, CELL);
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1.0F, alpha)));
        g.drawImage(sub, (int) (x - size / 2), (int) (y - size / 2), (int) size, (int) size, null);
        g.setComposite(old);
    }
}
