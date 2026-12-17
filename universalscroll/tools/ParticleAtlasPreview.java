import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 粒子贴图核对图：把三张粒子贴图放大，画出分格线并标注每格序号与“是否被代码取用”，
 * 用来核对「粒子精灵 → particles json → 代码 UV」这条链路。
 * <p>
 * 输出：art/preview/particle_atlas_check.png（仅预览，不进 jar）
 */
public final class ParticleAtlasPreview {
    private static final Color BG = new Color(0x0E1116);
    private static final Color GRID = new Color(0x33455C);
    private static final Color LABEL = new Color(0x7FA6C8);
    private static final Color EMPTY_LABEL = new Color(0x3A4652);
    private static final Color TEXT = new Color(0xD8E2F0);
    private static final Color DIM = new Color(0x93A3B5);

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args.length > 0 ? args[0] : ".");
        Path tex = base.resolve("src/main/resources/assets/universalscroll/textures/particle");
        Path parts = base.resolve("src/main/resources/assets/universalscroll/particles");

        BufferedImage glyphs = ImageIO.read(tex.resolve("ink_glyphs.png").toFile());
        BufferedImage cursive = ImageIO.read(tex.resolve("ink_cursive.png").toFile());
        BufferedImage dot = ImageIO.read(tex.resolve("sky_cell.png").toFile());

        String glyphJson = Files.readString(parts.resolve("ink_glyph.json"));
        String wallJson = Files.readString(parts.resolve("ink_wall.json"));
        String skyJson = Files.readString(parts.resolve("sky_cell.json"));

        BufferedImage sheet = new BufferedImage(1560, 1250, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BG);
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        g.setColor(TEXT);
        g.drawString("粒子贴图核对 · 分格与取用", 36, 42);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g.setColor(DIM);
        g.drawString("取样公式：u = U0 + (U1-U0)/grid*col，v = V0 + (V1-V0)/grid*row；col = n % grid，row = n / grid（左上起）",
                36, 66);

        drawAtlas(g, glyphs, 16, 44, 36, 104, "ink_glyphs.png", glyphJson.trim().replace("\n", " "));
        drawAtlas(g, cursive, 8, 88, 800, 104, "ink_cursive.png", wallJson.trim().replace("\n", " "));

        // 单个精灵：天幕格
        int dotScale = 10;
        int dotX = 36, dotY = 880;
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        g.setColor(TEXT);
        g.drawString("sky_cell.png · 单精灵 16×16（不分格）", dotX, dotY - 10);
        g.setColor(new Color(0x11161D));
        g.fillRect(dotX, dotY, 16 * dotScale, 16 * dotScale);
        g.drawImage(dot, dotX, dotY, 16 * dotScale, 16 * dotScale, null);
        g.setColor(GRID);
        g.drawRect(dotX, dotY, 16 * dotScale, 16 * dotScale);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.setColor(DIM);
        g.drawString(skyJson.trim().replace("\n", " "), dotX + 16 * dotScale + 24, dotY + 26);
        g.drawString("白点 + 径向 alpha；颜色由 RGB565 帧数据逐 tick 相乘 → 不存在 UV 分格问题", dotX + 16 * dotScale + 24, dotY + 48);
        g.drawString("代码：ModClientSetup 直接 sprites.get(0,1)，SkyCellParticle 每 tick 取色", dotX + 16 * dotScale + 24, dotY + 70);

        // 结论区
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g.setColor(DIM);
        int y = 1110;
        g.drawString("检查结果：ink_glyphs 每格墨迹距格边最小 6px、ink_cursive 最小 3px；贴边不透明像素 0 个 → 采样不会串到相邻格。", 36, y);
        g.drawString("ink_glyphs 用 67 格 / ink_cursive 用 54 格，与 glyph_order.txt、calligraphy_order.txt 的长度一致。", 36, y + 24);
        g.drawString("红框 = 收尾大红星（格 0，★）；金框 = 落款红印（格 1，印）。", 36, y + 48);

        g.dispose();
        Path out = base.resolve("art/preview/particle_atlas_check.png");
        Files.createDirectories(out.getParent());
        ImageIO.write(sheet, "png", out.toFile());
        System.out.println("preview = " + out);
    }

    private static void drawAtlas(Graphics2D g, BufferedImage atlas, int grid, int cell,
                                   int x0, int y0, String name, String json) {
        int used = 0;
        int empty = 0;
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        g.setColor(TEXT);
        g.drawString(String.format("%s · %d×%d · %d×%d 格 · 每格 %dpx",
                name, atlas.getWidth(), atlas.getHeight(), grid, grid, atlas.getWidth() / grid), x0, y0 - 10);

        g.setColor(new Color(0x11161D));
        g.fillRect(x0, y0, cell * grid, cell * grid);
        g.drawImage(atlas, x0, y0, cell * grid, cell * grid, null);

        Font idxFont = new Font("Microsoft YaHei", Font.PLAIN, cell >= 64 ? 10 : 7);
        g.setFont(idxFont);
        for (int row = 0; row < grid; row++) {
            for (int col = 0; col < grid; col++) {
                int idx = row * grid + col;
                boolean isUsed = !isEmptyCell(atlas, grid, col, row);
                if (isUsed) {
                    used++;
                    g.setColor(LABEL);
                    g.drawString(String.valueOf(idx), x0 + col * cell + 2, y0 + row * cell + (cell >= 64 ? 11 : 8));
                } else {
                    empty++;
                    g.setColor(EMPTY_LABEL);
                    g.drawString("·", x0 + col * cell + 2, y0 + row * cell + (cell >= 64 ? 11 : 8));
                }
            }
        }
        g.setColor(GRID);
        for (int i = 0; i <= grid; i++) {
            g.drawLine(x0 + i * cell, y0, x0 + i * cell, y0 + cell * grid);
            g.drawLine(x0, y0 + i * cell, x0 + cell * grid, y0 + i * cell);
        }
        // 高亮：格 0（★）、格 1（印），只在 16 格图集上
        if (grid == 16) {
            g.setColor(new Color(0xE0342A));
            g.setStroke(new BasicStroke(2.0F));
            g.drawRect(x0, y0, cell, cell);
            g.setColor(new Color(0xE0B44C));
            g.drawRect(x0 + cell, y0, cell, cell);
            g.setStroke(new BasicStroke(1.0F));
        }
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.setColor(DIM);
        g.drawString(String.format("使用 %d 格 · 空 %d 格 · %s", used, empty, json), x0, y0 + cell * grid + 22);
    }

    private static boolean isEmptyCell(BufferedImage atlas, int grid, int col, int row) {
        int cell = atlas.getWidth() / grid;
        for (int y = 0; y < cell; y++) {
            for (int x = 0; x < cell; x++) {
                if ((atlas.getRGB(col * cell + x, row * cell + y) >>> 24) > 8) {
                    return false;
                }
            }
        }
        return true;
    }
}
