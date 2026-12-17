import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 生成两颗红星的物品图标（16x16）与「天幕」粒子贴图，并输出放大对照图。
 * <p>
 * 图标规则（和原版物品图标一致）：
 * <ul>
 *   <li>16x16、8bit RGBA、非交错，只用硬像素，不做抗锯齿；</li>
 *   <li>四周至少留 1px 全透明边——贴边的不透明像素在图集里会被相邻 sprite 的采样污染，
 *       表现就是图标边缘出现杂色块；</li>
 *   <li>深色描边 + 主色 + 左上高光三层，保证 16px 下形状可读。</li>
 * </ul>
 */
public final class SkyIconTool {
    private static final int SIZE = 16;

    /** 红五星遮罩：整体占 x1..14、y1..14，四周各留 1px 透明边。 */
    private static final String[] STAR_ROWS = {
            "................",
            ".......##.......",
            ".......##.......",
            "......####......",
            "......####......",
            ".....######.....",
            ".##############.",
            ".##############.",
            "..############..",
            "...##########...",
            "...##########...",
            "..#####..#####..",
            "..#####..#####..",
            "...####..####...",
            "...##......##...",
            "................"
    };

    /** 天幕里的小红五星：12x12，放到 x2..13 / y2..13，与金框之间留 1px 幕布。 */
    private static final String[] SKY_STAR_ROWS = {
            ".....##.....",
            ".....##.....",
            "....####....",
            "...######...",
            "############",
            "############",
            ".##########.",
            "..########..",
            "..###..###..",
            ".####..####.",
            ".###....###.",
            ".##......##."
    };

    private static final int RIM = 0x8A1712;
    private static final int BASE = 0xD02B25;
    private static final int LIGHT = 0xE05345;
    private static final int DARK = 0xA81418;
    private static final int GOLD = 0xE0B44C;
    private static final int GOLD_DARK = 0xA97C25;
    private static final int SKY_TOP = 0x2A4A7A;
    private static final int SKY_BOTTOM = 0x3E6FA8;

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args.length > 0 ? args[0] : ".");

        BufferedImage star = drawStarIcon();
        Path starPath = base.resolve("src/main/resources/assets/universalscroll/textures/item/red_star.png");
        Files.createDirectories(starPath.getParent());
        ImageIO.write(star, "png", starPath.toFile());

        BufferedImage sky = drawSkyIcon();
        Path skyPath = base.resolve("src/main/resources/assets/universalscroll/textures/item/red_star_sky.png");
        ImageIO.write(sky, "png", skyPath.toFile());

        BufferedImage dot = drawParticleDot();
        Path dotPath = base.resolve("src/main/resources/assets/universalscroll/textures/particle/sky_cell.png");
        Files.createDirectories(dotPath.getParent());
        ImageIO.write(dot, "png", dotPath.toFile());

        Path preview = base.resolve("art/preview/red_star_icons.png");
        Files.createDirectories(preview.getParent());
        composePreview(star, sky, preview.toFile());

        System.out.println("red_star      = " + starPath);
        System.out.println("red_star_sky  = " + skyPath);
        System.out.println("sky_cell      = " + dotPath);
        System.out.println("preview       = " + preview);
    }

    /** 纯红五星：透明底、深红描边、左上高光。 */
    private static BufferedImage drawStarIcon() {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        boolean[][] mask = maskFromRows(STAR_ROWS);
        paintStar(img, mask, RIM, BASE, LIGHT, DARK);
        return img;
    }

    /**
     * 「红星·天幕」：亮蓝色幕布 + 金色描边框 + 正中红五星 + 四角星点。
     * 之前的深蓝底色在创造页签的深色背景里几乎看不见，所以整体提亮并加金边。
     */
    private static BufferedImage drawSkyIcon() {
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        // 幕布：x1..14 / y1..14，留 1px 透明边
        for (int y = 1; y <= 14; y++) {
            for (int x = 1; x <= 14; x++) {
                boolean frame = x == 1 || x == 14 || y == 1 || y == 14;
                if (frame) {
                    // 金框：上亮下暗
                    img.setRGB(x, y, 0xFF000000 | (y <= 2 ? GOLD : GOLD_DARK));
                } else {
                    img.setRGB(x, y, 0xFF000000 | mix(SKY_TOP, SKY_BOTTOM, (y - 1) / 13.0D));
                }
            }
        }
        // 正中红五星：12x12，居中放在幕布上
        boolean[][] star = maskFromRows(SKY_STAR_ROWS, 2, 2);
        paintStar(img, star, 0x6B0F0C, BASE, LIGHT, DARK);
        // 四角星点
        img.setRGB(2, 2, 0xFFFFFFFF);
        img.setRGB(13, 2, 0xFFDCEAFF);
        img.setRGB(2, 13, 0xFFDCEAFF);
        img.setRGB(13, 13, 0xFFFFFFFF);
        return img;
    }

    // ---------------- 绘制 ----------------

    private static boolean[][] maskFromRows(String[] rows) {
        return maskFromRows(rows, 0, 0);
    }

    private static boolean[][] maskFromRows(String[] rows, int offsetX, int offsetY) {
        boolean[][] m = new boolean[SIZE][SIZE];
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); x++) {
                if (row.charAt(x) != '.') {
                    int px = x + offsetX;
                    int py = y + offsetY;
                    if (px >= 0 && px < SIZE && py >= 0 && py < SIZE) {
                        m[py][px] = true;
                    }
                }
            }
        }
        // 强制 1px 透明边：贴边像素一定会在图集里被邻居污染
        for (int i = 0; i < SIZE; i++) {
            m[0][i] = false;
            m[SIZE - 1][i] = false;
            m[i][0] = false;
            m[i][SIZE - 1] = false;
        }
        return m;
    }

    /** 描边（外轮廓）/ 高光（左上）/ 阴影（底部）/ 主色。 */
    private static void paintStar(BufferedImage img, boolean[][] m, int rim, int base, int light, int dark) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!m[y][x]) {
                    continue;
                }
                boolean boundary = (x == 0 || !m[y][x - 1]) || (x == SIZE - 1 || !m[y][x + 1])
                        || (y == 0 || !m[y - 1][x]) || (y == SIZE - 1 || !m[y + 1][x]);
                int color;
                if (boundary) {
                    color = rim;
                } else if (x + y <= 13) {
                    color = light;
                } else if (y >= 11) {
                    color = dark;
                } else {
                    color = base;
                }
                img.setRGB(x, y, 0xFF000000 | color);
            }
        }
    }

    /** 天幕粒子贴图：白色径向光点，颜色由客户端 RGB565 逐帧着色。 */
    private static BufferedImage drawParticleDot() {
        // 天幕格必须是“实心方块”：任何柔边都会让相邻格之间透出天空，整块幕布就散成点阵。
        BufferedImage img = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                img.setRGB(x, y, 0xFFFFFFFF);
            }
        }
        return img;
    }

    private static void composePreview(BufferedImage star, BufferedImage sky, File out) throws Exception {
        int cell = 128;
        int pad = 32;
        BufferedImage sheet = new BufferedImage(2 * cell + 3 * pad, 2 * (cell + 46) + pad, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));

        // 深色背景（创造页签）
        g.setColor(new Color(0x14181F));
        g.fillRect(0, 0, sheet.getWidth(), cell + 46 + pad / 2);
        g.setColor(new Color(0x0C0F14));
        g.fillRect(pad, pad, cell + 8, cell + 8);
        g.setColor(new Color(0x11161D));
        g.fillRect(pad + 4, pad + 4, cell, cell);
        g.drawImage(star, pad + 4, pad + 4, cell, cell, null);
        g.drawImage(sky, pad + cell + pad + 4, pad + 4, cell, cell, null);

        // 浅色背景
        int y2 = cell + 46 + pad / 2;
        g.setColor(new Color(0xE6E6E6));
        g.fillRect(0, y2, sheet.getWidth(), sheet.getHeight() - y2);
        g.setColor(new Color(0xCFCFCF));
        g.fillRect(pad, y2, cell + 8, cell + 8);
        g.fillRect(pad + cell + pad, y2, cell + 8, cell + 8);
        g.drawImage(star, pad + 4, y2 + 4, cell, cell, null);
        g.drawImage(sky, pad + cell + pad + 4, y2 + 4, cell, cell, null);

        g.setColor(new Color(0xD8E2F0));
        g.drawString("red_star 五角星 16×16", pad + 4, pad + cell + 26);
        g.drawString("red_star_sky 红星·天幕 16×16", pad + cell + pad + 4, pad + cell + 26);
        g.setColor(new Color(0x3A3F46));
        g.drawString("同上（浅色背景）", pad + 4, y2 + cell + 26);
        g.drawString("8 倍放大 · 最近邻 · 四周 1px 透明", pad, sheet.getHeight() - 10);
        g.dispose();
        ImageIO.write(sheet, "png", out);
    }

    private static int mix(int a, int b, double t) {
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int) (ar + (br - ar) * t) << 16) | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }
}
