import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 手稿字阵间距的离线对照：按 RedStarShow 的真实排版规则，
 * 分别渲染「改前 3.8 / 3.3」与「改后 4.4 / 3.05」两版。
 */
public final class ManuscriptTool {
    private static final int COLS = 10;
    private static final int ROWS = 9;
    private static final String TITLE = "浪淘沙·北戴河";
    private static final String AUTHOR = "毛泽东";
    private static final String POEM =
            "大雨落幽燕，白浪滔天，秦皇岛外打鱼船。一片汪洋都不见，知向谁边？"
                    + "往事越千年，魏武挥鞭，东临碣石有遗篇。萧瑟秋风今又是，换了人间。";
    private static final char SEAL = '印';

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args.length > 0 ? args[0] : ".");
        BufferedImage atlas = ImageIO.read(base.resolve(
                "src/main/resources/assets/universalscroll/textures/particle/ink_glyphs.png").toFile());
        String order = Files.readString(base.resolve(
                "src/main/resources/assets/universalscroll/particle/glyph_order.txt"), StandardCharsets.UTF_8).trim();

        BufferedImage sheet = new BufferedImage(1520, 900, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x0A0C10));
        g.fillRect(0, 0, 1520, 900);

        drawPage(g, atlas, order, 40, 120, 13.0D, 3.8D, 3.3D,
                "改前：字距 3.8 · 单字 3.3（空隙仅 0.5，笔画压字）");
        drawPage(g, atlas, order, 800, 120, 13.0D, 4.4D, 3.05D,
                "改后：字距 4.4 · 单字 3.05（空隙 1.35，约 30% 留白）");

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 24));
        g.setColor(new Color(0xF2F6FF));
        g.drawString("《浪淘沙·北戴河》手稿字阵间距对照", 40, 52);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g.setColor(new Color(0x9FB3CC));
        g.drawString("同一字距下的等比例排版示意；版面仍在 34 格外，字距拉开后整页约 60° 高，落在视野内", 42, 78);
        g.drawString("游戏内单字约 3.1°（1080p 下约 88px），字与字之间留出可辨认的缝", 42, 100);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        g.setColor(new Color(0x7F93AD));
        g.drawString("左：8 列正文 × 9 字，列 0 标题、列 1 落款与红印", 40, 860);
        g.drawString("右：同样的 64 字与落款，仅拉开字距并缩小单字占位", 800, 860);

        g.dispose();
        Path out = base.resolve("art/preview/manuscript_spacing.png");
        Files.createDirectories(out.getParent());
        ImageIO.write(sheet, "png", out.toFile());
        System.out.println("preview = " + out);
    }

    private static void drawPage(Graphics2D g, BufferedImage atlas, String order,
                                 int x0, int y0, double px, double spacing, double glyphSize,
                                 String caption) {
        int panelW = 680;
        int panelH = 720;
        g.setColor(new Color(0x121722));
        g.fillRect(x0, y0, panelW, panelH);
        g.setColor(new Color(0x1E2735));
        g.drawRect(x0, y0, panelW, panelH);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g.setColor(new Color(0xDCE6F4));
        g.drawString(caption, x0 + 16, y0 + 28);

        double cx = (COLS - 1) / 2.0D;
        double cy = (ROWS - 1) / 2.0D;
        double pageW = (COLS - 1) * spacing;
        double pageH = (ROWS - 1) * spacing;
        double originX = x0 + panelW / 2.0D;
        double originY = y0 + 28 + (panelH - 60) / 2.0D;

        // 版面边框，方便看整页范围
        g.setColor(new Color(0x232D3C));
        g.drawRect((int) (originX - pageW / 2 * px) - 10, (int) (originY - pageH / 2 * px) - 10,
                (int) (pageW * px) + 20, (int) (pageH * px) + 20);

        place(g, atlas, order, TITLE, 0, 1, cx, cy, originX, originY, px, spacing, 3.2D);
        place(g, atlas, order, AUTHOR, 1, 3, cx, cy, originX, originY, px, spacing, 2.4D);

        for (int col = 0; col < 8; col++) {
            int start = col * 9;
            if (start >= POEM.length()) {
                break;
            }
            String chunk = POEM.substring(start, Math.min(POEM.length(), start + 9));
            place(g, atlas, order, chunk, 2 + col, 0, cx, cy, originX, originY, px, spacing, glyphSize);
        }

        // 红印
        drawGlyph(g, atlas, order.indexOf(SEAL), originX + (cx - 1) * spacing * px,
                originY - (cy - 7) * spacing * px, 2.8D * px, 0xD0201A);
    }

    private static void place(Graphics2D g, BufferedImage atlas, String order, String text,
                              int col, int startRow, double cx, double cy,
                              double originX, double originY, double px,
                              double spacing, double glyphSize) {
        for (int i = 0; i < text.length(); i++) {
            int row = startRow + i;
            if (row >= ROWS) {
                break;
            }
            int idx = order.indexOf(text.charAt(i));
            drawGlyph(g, atlas, idx < 0 ? 0 : idx,
                    originX + (cx - col) * spacing * px,
                    originY - (cy - row) * spacing * px,
                    glyphSize * px, 0xFFF2DF);
        }
    }

    private static void drawGlyph(Graphics2D g, BufferedImage atlas, int index,
                                  double cx, double cy, double size, int rgb) {
        int cell = atlas.getWidth() / 16;
        int sx = (index & 15) * cell;
        int sy = (index >> 4) * cell;
        int px = Math.max(1, (int) Math.round(size));
        BufferedImage out = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < px; y++) {
            int ay = sy + y * cell / px;
            for (int x = 0; x < px; x++) {
                int ax = sx + x * cell / px;
                int src = atlas.getRGB(ax, ay);
                int alpha = (src >>> 24) & 0xFF;
                if (alpha < 8) {
                    continue;
                }
                out.setRGB(x, y, (alpha << 24) | (rgb & 0xFFFFFF));
            }
        }
        g.drawImage(out, (int) (cx - px / 2.0D), (int) (cy - px / 2.0D), null);
    }
}
