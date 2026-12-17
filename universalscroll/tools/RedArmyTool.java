import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 红军主题素材生成器：
 *  1) 以原版 iron_layer_1/2 为底，按灰度重上色成套红军灰蓝军装，并在帽徽位置画红星；
 *  2) 生成五角星与四件军装的 64x64 物品图标；
 *  3) 生成《浪淘沙·北戴河》粒子字形图集（512x512，16x16 格，每格 32px）；
 *  4) 输出放大预览拼图。
 */
public final class RedArmyTool {

    static final String ROOT = "D:/mod移植/2026-11-13/addons/universalscroll/src/main/resources/assets/universalscroll";
    static final String TEX_ITEM = ROOT + "/textures/item";
    static final String TEX_ARMOR = ROOT + "/textures/models/armor";
    static final String TEX_PARTICLE = ROOT + "/textures/particle";
    static final String PARTICLES = ROOT + "/particles";
    static final String GLYPH_DATA = ROOT + "/particle";
    static final String PREVIEW = "D:/mod移植/2026-11-13/addons/universalscroll/art/preview";
    static final String SRC = "D:/mod移植/2026-11-13/addons/universalscroll/art/tmp";

    static final String TITLE = "浪淘沙·北戴河";
    static final String AUTHOR = "毛泽东";
    static final String POEM =
            "大雨落幽燕，白浪滔天，秦皇岛外打鱼船。一片汪洋都不见，知向谁边？"
                    + "往事越千年，魏武挥鞭，东临碣石有遗篇。萧瑟秋风今又是，换了人间。";
    static final String EXTRA = "★印";

    static final int CELL = 64;
    static final int GRID = 16;
    static final int ATLAS = CELL * GRID;

    public static void main(String[] args) throws Exception {
        new File(TEX_ITEM).mkdirs();
        new File(TEX_ARMOR).mkdirs();
        new File(TEX_PARTICLE).mkdirs();
        new File(PARTICLES).mkdirs();
        new File(GLYPH_DATA).mkdirs();
        new File(PREVIEW).mkdirs();

        recolorArmor(SRC + "/iron_layer_1.png", TEX_ARMOR + "/red_army_layer_1.png", true, true);
        recolorArmor(SRC + "/iron_layer_2.png", TEX_ARMOR + "/red_army_layer_2.png", false, false);

        // 两颗红星的物品图标由 SkyIconTool 统一生成（带 1px 透明边约束），这里只读取用于预览，
        // 避免两处写法不一致又把图标改回贴边版本。
        BufferedImage star = new File(TEX_ITEM + "/red_star.png").exists()
                ? ImageIO.read(new File(TEX_ITEM + "/red_star.png"))
                : drawStarIcon();
        BufferedImage cap = drawCapIcon();
        BufferedImage tunic = drawTunicIcon();
        BufferedImage trousers = drawTrousersIcon();
        BufferedImage boots = drawBootsIcon();
        save(cap, TEX_ITEM + "/red_army_cap.png");
        save(tunic, TEX_ITEM + "/red_army_tunic.png");
        save(trousers, TEX_ITEM + "/red_army_trousers.png");
        save(boots, TEX_ITEM + "/red_army_boots.png");

        String order = buildOrder();
        BufferedImage atlas = drawGlyphAtlas(order);
        save(atlas, TEX_PARTICLE + "/ink_glyphs.png");
        Files.writeString(new File(GLYPH_DATA + "/glyph_order.txt").toPath(), order, StandardCharsets.UTF_8);
        Files.writeString(new File(PARTICLES + "/ink_glyph.json").toPath(),
                "{\n  \"textures\": [\n    \"universalscroll:particle/ink_glyphs\"\n  ]\n}\n",
                StandardCharsets.UTF_8);

        BufferedImage effectIcon = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
        Graphics2D eg = effectIcon.createGraphics();
        eg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        drawStar(eg, 9, 9.5, 8, 0xD7261F, 0xF3C24B);
        eg.dispose();
        new File(ROOT + "/textures/mob_effect").mkdirs();
        save(effectIcon, ROOT + "/textures/mob_effect/red_army_guard.png");

        composePreview(star, cap, tunic, trousers, boots, atlas);
        layoutPreview(atlas, order);
        System.out.println("glyph count = " + order.length());
        System.out.println("order = " + order);
        System.out.println("done");
    }

    // ---------------- armor ----------------

    /** 按原版铁甲的版式重画：低饱和灰蓝、两块明暗面、1px 深色描边，保留全部 UV 布局。 */
    static void recolorArmor(String srcPath, String dstPath, boolean helmet, boolean tunic) throws IOException {
        BufferedImage src = ImageIO.read(new File(srcPath));
        int w = src.getWidth();
        int h = src.getHeight();
        int outline = 0x1B232A, dark = 0x384D58, base = 0x516974, light = 0x6E8894;
        int[] out = new int[w * h];
        boolean[] opaque = new boolean[w * h];
        double[] lum = new double[w * h];
        int n = 0;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                if (a < 128) {
                    out[i] = 0;
                    lum[i] = -1.0D;
                    continue;
                }
                opaque[i] = true;
                int r = (argb >> 16) & 0xFF, g = (argb >> 8) & 0xFF, b = argb & 0xFF;
                lum[i] = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                n++;
            }
        }
        // 3x3 平滑后再量化，去掉原图的细碎渐变，只留受光/背光两块面。
        double[] smooth = new double[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (!opaque[i]) {
                    continue;
                }
                double sum = 0.0D;
                int count = 0;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h) {
                            continue;
                        }
                        int j = ny * w + nx;
                        if (opaque[j]) {
                            sum += lum[j];
                            count++;
                        }
                    }
                }
                smooth[i] = count == 0 ? lum[i] : sum / count;
            }
        }
        double[] sorted = new double[n];
        int idx = 0;
        for (int i = 0; i < w * h; i++) {
            if (opaque[i]) {
                sorted[idx++] = smooth[i];
            }
        }
        Arrays.sort(sorted);
        double t1 = n == 0 ? 0.35D : sorted[(int) (n * 0.40)];
        double t2 = n == 0 ? 0.65D : sorted[(int) (n * 0.74)];
        for (int i = 0; i < w * h; i++) {
            if (opaque[i]) {
                out[i] = smooth[i] < t1 ? dark : (smooth[i] < t2 ? base : light);
            }
        }
        // 1px 描边：任何贴着透明区域的实心像素改成描边色。
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (!opaque[i]) {
                    continue;
                }
                boolean edge = x == 0 || y == 0 || x == w - 1 || y == h - 1
                        || !opaque[i - 1] || !opaque[i + 1] || !opaque[i - w] || !opaque[i + w];
                if (edge) {
                    out[i] = outline;
                }
            }
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (opaque[i]) {
                    img.setRGB(x, y, 0xFF000000 | out[i]);
                }
            }
        }
        if (helmet) {
            // 帽徽：纯色红星 + 深红描边，不画渐变。
            drawStar(img, 12.0, 4.2, 3.0, 0xD02B25, 0x8A1712);
        }
        if (tunic) {
            drawTunicDetails(img);
        }
        save(img, dstPath);
    }

    /** 上衣正面：深色立领、竖直门襟扣线、棕色腰带、腰侧挎包（原版 humanoid 层 UV 不变）。 */
    static void drawTunicDetails(BufferedImage img) {
        int outline = 0x1B232A, light = 0x6E8894, darkCloth = 0x2C3A42;
        int brown = 0x7A5638, darkBrown = 0x553B27;
        // 立领：只涂实心像素，保持原版领口开孔。
        for (int y = 20; y <= 21; y++) {
            img.setRGB(20, y, 0xFF000000 | darkCloth);
            img.setRGB(21, y, 0xFF000000 | darkCloth);
            img.setRGB(26, y, 0xFF000000 | darkCloth);
            img.setRGB(27, y, 0xFF000000 | darkCloth);
        }
        // 门襟 + 扣点
        for (int y = 22; y <= 30; y++) {
            img.setRGB(23, y, 0xFF000000 | light);
            img.setRGB(24, y, 0xFF000000 | light);
        }
        for (int y = 23; y <= 29; y += 2) {
            img.setRGB(23, y, 0xFF000000 | outline);
        }
        // 腰带
        for (int x = 20; x <= 27; x++) {
            img.setRGB(x, 27, 0xFF000000 | brown);
            img.setRGB(x, 28, 0xFF000000 | darkBrown);
        }
        // 挎包
        for (int y = 29; y <= 30; y++) {
            for (int x = 22; x <= 25; x++) {
                img.setRGB(x, y, 0xFF000000 | brown);
            }
        }
        img.setRGB(22, 29, 0xFF000000 | darkBrown);
        img.setRGB(23, 29, 0xFF000000 | darkBrown);
    }

    // ---------------- icons (16x16, 原版风格) ----------------

    static final int ICON = 16;

    static final Map<Character, Integer> PALETTE = Map.of(
            'K', 0x1B232A,
            'B', 0x516974,
            'S', 0x384D58,
            'L', 0x6E8894,
            'N', 0x2C3A42,
            'R', 0xD02B25,
            'T', 0xE05345,
            'D', 0x8A1712,
            'G', 0x7A5638,
            'H', 0x553B27);

    static BufferedImage icon(String[] rows) {
        BufferedImage img = new BufferedImage(ICON, ICON, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < rows.length && y < ICON; y++) {
            String row = rows[y];
            if (row.length() > ICON) {
                throw new IllegalArgumentException("row " + y + " too long (" + row.length() + "): " + row);
            }
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (c == '.') {
                    continue;
                }
                Integer rgb = PALETTE.get(c);
                if (rgb == null) {
                    throw new IllegalArgumentException("unknown color '" + c + "' at " + x + "," + y);
                }
                img.setRGB(x, y, 0xFF000000 | rgb);
            }
        }
        return img;
    }

    static final String[] STAR_ROWS = {
            "................",
            ".......DD.......",
            "......DTTD......",
            "......DTTD......",
            ".....DTTRRD.....",
            "DDDDDTTRRRRDDDDD",
            "DRRRRRRRRRRRRRRD",
            ".DDDRRRRRRRRDDD.",
            "...DRRRRRRRRD...",
            "..DRRRRRRRRRRD..",
            "..DRRRRDDRRRRD..",
            ".DRRRRD..DRRRRD.",
            ".DRRRD....DRRRD.",
            ".DDDD......DDDD.",
            "................",
            "................"
    };

    static final String[] CAP_ROWS = {
            "................",
            ".....KKKKKK.....",
            "...KKBBBBBBKK...",
            "..KBBBBBBBBBBK..",
            ".KBBBBBBBBBBBBK.",
            ".KBBBBKKKKBBBBK.",
            ".KBBBKRRRRKBBBK.",
            ".KBBBKRRRRKBBBK.",
            ".KBBBBKKKKBBBBK.",
            ".KKKKKKKKKKKKKK.",
            "KSSSSSSSSSSSSSSK",
            "KSSSSSSSSSSSSSSK",
            ".KKKKKKKKKKKKKK.",
            "................",
            "................",
            "................"
    };

    static final String[] TUNIC_ROWS = {
            "................",
            "....KKKKKKKK....",
            "...KBBBBBBBBK...",
            "..KBBBBBBBBBBK..",
            "..KBBBBBBBBBBK..",
            "..KBBBBBBBBBBK..",
            ".KKBBBBBBBBBBKK.",
            "KBBBBBBBBBBBBBBK",
            "KBBBBBBBBBBBBBBK",
            ".KKBBBBBBBBBBKK.",
            "...KBBBBBBBBK...",
            "...KBBBBBBBBK...",
            "...KBBBBBBBBK...",
            "...KBBBBBBBBK...",
            "...KKKKKKKKKK...",
            "................"
    };

    static final String[] TROUSERS_ROWS = {
            "................",
            "..KKKKKKKKKKKK..",
            ".KBBBBBBBBBBBBK.",
            ".KBBBBBBBBBBBBK.",
            ".KBBBBBBBBBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KBBBBK..KBBBBK.",
            ".KNNNNK..KNNNNK.",
            ".KNNNNK..KNNNNK.",
            ".KKKKKK..KKKKKK.",
            "................",
            "................"
    };

    static final String[] BOOTS_ROWS = {
            "................",
            "................",
            "..KKKK....KKKK..",
            "..KBBK....KBBK..",
            "..KBSK....KSBK..",
            "..KBBK....KBBK..",
            "..KBSK....KSBK..",
            "..KBBK....KBBK..",
            "..KBBK....KBBK..",
            ".KBBBK....KBBBK.",
            ".KKKKK....KKKKK.",
            ".KNNNK....KNNNK.",
            "KNNNNNK..KNNNNNK",
            "KKKKKKK..KKKKKKK",
            "................",
            "................"
    };

    static BufferedImage drawStarIcon() {
        return icon(STAR_ROWS);
    }

    static BufferedImage drawCapIcon() {
        BufferedImage img = icon(CAP_ROWS);
        drawStarCrisp(img, 8.0, 6.6, 3.5, 0xD02B25, 0x8A1712);
        return img;
    }

    static BufferedImage drawTunicIcon() {
        BufferedImage img = icon(TUNIC_ROWS);
        int darkCloth = 0x2C3A42, lightCloth = 0x6E8894, outline = 0x1B232A;
        int brown = 0x7A5638, darkBrown = 0x553B27;
        // 深色立领
        for (int x = 6; x <= 9; x++) {
            img.setRGB(x, 2, 0xFF000000 | darkCloth);
            img.setRGB(x, 3, 0xFF000000 | darkCloth);
        }
        // 竖直门襟 + 深色扣点
        for (int y = 4; y <= 13; y++) {
            img.setRGB(7, y, 0xFF000000 | lightCloth);
            img.setRGB(8, y, 0xFF000000 | lightCloth);
        }
        for (int y = 5; y <= 12; y += 2) {
            img.setRGB(7, y, 0xFF000000 | outline);
        }
        // 棕色腰带（单行）
        for (int x = 2; x <= 13; x++) {
            img.setRGB(x, 9, 0xFF000000 | brown);
        }
        // 腰侧挎包
        img.setRGB(10, 10, 0xFF000000 | darkBrown);
        img.setRGB(11, 10, 0xFF000000 | darkBrown);
        img.setRGB(10, 11, 0xFF000000 | brown);
        img.setRGB(11, 11, 0xFF000000 | brown);
        return img;
    }

    static BufferedImage drawTrousersIcon() {
        return icon(TROUSERS_ROWS);
    }

    static BufferedImage drawBootsIcon() {
        return icon(BOOTS_ROWS);
    }

    // ---------------- glyph atlas ----------------

    static String buildOrder() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < EXTRA.length(); i++) add(sb, EXTRA.charAt(i));
        for (int i = 0; i < TITLE.length(); i++) add(sb, TITLE.charAt(i));
        for (int i = 0; i < AUTHOR.length(); i++) add(sb, AUTHOR.charAt(i));
        for (int i = 0; i < POEM.length(); i++) add(sb, POEM.charAt(i));
        return sb.toString();
    }

    static void add(StringBuilder sb, char c) {
        if (sb.indexOf(String.valueOf(c)) < 0) sb.append(c);
    }

    static Font pickCjkFont() {
        String[] names = {"KaiTi", "STKaiti", "SimSun", "NSimSun", "FangSong", "Microsoft YaHei", "SimHei", "DengXian"};
        Set<String> available = new HashSet<>(Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames(Locale.CHINA)));
        for (String n : names) if (available.contains(n)) return new Font(n, Font.PLAIN, CELL - 2);
        return new Font(Font.SERIF, Font.PLAIN, CELL - 2);
    }

    static BufferedImage drawGlyphAtlas(String order) {
        BufferedImage img = new BufferedImage(ATLAS, ATLAS, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Font font = pickCjkFont().deriveFont(Font.PLAIN, CELL - 12.0F);
        FontRenderContext frc = new FontRenderContext(null, false, false);
        for (int i = 0; i < order.length() && i < GRID * GRID; i++) {
            int col = i % GRID, row = i / GRID;
            double cx = col * CELL, cy = row * CELL;
            char c = order.charAt(i);
            Shape shape;
            if (c == '★') {
                shape = starPath(cx + CELL / 2.0, cy + CELL / 2.0, CELL * 0.38, CELL * 0.16);
            } else {
                GlyphVector gv = font.createGlyphVector(frc, String.valueOf(c));
                Shape raw = gv.getOutline();
                Rectangle2D b = raw.getBounds2D();
                double tx = cx + (CELL - b.getWidth()) / 2.0 - b.getX();
                double ty = cy + (CELL - b.getHeight()) / 2.0 - b.getY();
                shape = AffineTransform.getTranslateInstance(tx, ty).createTransformedShape(raw);
            }
            // 三层：深色描边包住字形 → 暖白实心主墨（远处对比度靠它）→ 内侧底部压一层暖褐渐变，
            // 粒子只裁自己那一格时仍有纸墨的体积与光泽。
            g.setStroke(new BasicStroke(Math.max(2.4F, CELL / 22.0F),
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x1A1C22));
            g.draw(shape);

            g.setColor(new Color(0xFFF6E2));
            g.fill(shape);

            Shape oldClip = g.getClip();
            g.clip(shape);
            g.setPaint(new GradientPaint(0.0F, (float) (cy + CELL * 0.10F),
                    new Color(255, 246, 226, 0), 0.0F, (float) (cy + CELL),
                    new Color(199, 154, 80, 120)));
            g.fillRect((int) cx - 2, (int) cy, CELL + 4, CELL);
            g.setClip(oldClip);
            g.setColor(Color.WHITE);
        }
        g.dispose();
        return img;
    }

    /** 离线预览：整篇字阵 + 单字放大（只用于检查排版与笔触，不进 jar）。 */
    static void layoutPreview(BufferedImage atlas, String order) throws IOException {
        int cols = 10, rows = 9, cell = 64, pad = 28;
        int zoom = 170;
        BufferedImage canvas = new BufferedImage(cols * cell + pad * 2 + zoom + 80,
                Math.max(rows * cell + pad * 2, zoom * 3 + 120), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = canvas.createGraphics();
        g.setColor(new Color(0x0C0E16));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // 纸面底与金边
        g.setColor(new Color(0x141824));
        g.fillRect(pad - 8, pad - 8, cols * cell + 16, rows * cell + 16);
        g.setColor(new Color(0x8A7038));
        g.drawRect(pad - 8, pad - 8, cols * cell + 16, rows * cell + 16);

        String poem = POEM;
        for (int c = 0; c < 8; c++) {
            String chunk = poem.substring(c * 8, c * 8 + 8);
            for (int r = 0; r < 8; r++) {
                drawCell(g, atlas, order, chunk.charAt(r),
                        pad + (7 - c) * cell, pad + r * cell, cell, null);
            }
        }
        for (int i = 0; i < TITLE.length(); i++) {
            drawCell(g, atlas, order, TITLE.charAt(i), pad + 9 * cell, pad + (1 + i) * cell, cell, null);
        }
        for (int i = 0; i < AUTHOR.length(); i++) {
            drawCell(g, atlas, order, AUTHOR.charAt(i), pad + 8 * cell, pad + (3 + i) * cell, cell, null);
        }
        drawCell(g, atlas, order, '印', pad + 8 * cell, pad + 7 * cell,
                (int) (cell * 0.8), new float[]{1.0F, 0.22F, 0.18F});

        // 单字放大
        int zx = cols * cell + pad * 2 + 20;
        drawCell(g, atlas, order, '雨', zx, pad, zoom, null);
        drawCell(g, atlas, order, '鞭', zx, pad + zoom + 8, zoom, null);
        drawCell(g, atlas, order, '印', zx, pad + (zoom + 8) * 2, zoom, new float[]{1.0F, 0.22F, 0.18F});
        g.dispose();
        ImageIO.write(canvas, "png", new File(PREVIEW + "/ink_layout_preview.png"));
    }

    static void drawCell(Graphics2D g, BufferedImage atlas, String order, char c,
                         int x, int y, int size, float[] tint) {
        int idx = order.indexOf(c);
        if (idx < 0) {
            return;
        }
        int sx = (idx % GRID) * CELL, sy = (idx / GRID) * CELL;
        BufferedImage cellImg = atlas.getSubimage(sx, sy, CELL, CELL);
        if (tint != null) {
            cellImg = tinted(cellImg, tint);
        }
        g.drawImage(cellImg, x, y, size, size, null);
    }

    static BufferedImage tinted(BufferedImage src, float[] tint) {
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (int) (((argb >> 16) & 0xFF) * tint[0]);
                int gg = (int) (((argb >> 8) & 0xFF) * tint[1]);
                int b = (int) ((argb & 0xFF) * tint[2]);
                out.setRGB(x, y, (a << 24) | (r << 16) | (gg << 8) | b);
            }
        }
        return out;
    }

    // ---------------- preview ----------------

    static void composePreview(BufferedImage star, BufferedImage cap, BufferedImage tunic,
                               BufferedImage trousers, BufferedImage boots, BufferedImage atlas) throws IOException {
        int cell = 256, pad = 16;
        BufferedImage sheet = new BufferedImage(cell * 3 + pad * 4, cell * 2 + pad * 3, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(0x2A2A2E));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        BufferedImage[] icons = {star, cap, tunic, trousers, boots};
        String[] names = {"red_star", "cap", "tunic", "trousers", "boots"};
        for (int i = 0; i < icons.length; i++) {
            int x = pad + (i % 3) * (cell + pad);
            int y = pad + (i / 3) * (cell + pad);
            g.drawImage(icons[i], x, y, cell, cell, null);
            g.setColor(Color.WHITE);
            g.drawString(names[i], x + 4, y + cell + 14);
        }
        // 第六格放字形图集缩略
        int x = pad + 2 * (cell + pad), y = pad + (cell + pad);
        g.drawImage(atlas, x, y, cell, cell, null);
        g.setColor(Color.WHITE);
        g.drawString("glyph atlas", x + 4, y + cell + 14);
        g.dispose();
        ImageIO.write(sheet, "png", new File(PREVIEW + "/red_army_sheet.png"));
    }

    // ---------------- helpers ----------------

    static void drawStar(BufferedImage img, double cx, double cy, double r, int fill, int rim) {
        Graphics2D g = img.createGraphics();
        drawStar(g, cx, cy, r, fill, rim);
        g.dispose();
    }

    static void drawStar(Graphics2D g, double cx, double cy, double r, int fill, int rim) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(rim));
        g.fill(starPath(cx, cy, r + 1.2, (r + 1.2) * 0.42));
        g.setColor(new Color(fill));
        g.fill(starPath(cx, cy, r, r * 0.42));
    }

    /** 16x16 图标用的无抗锯齿星星：边缘保持硬像素。 */
    static void drawStarCrisp(BufferedImage img, double cx, double cy, double r, int fill, int rim) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(new Color(rim));
        g.fill(starPath(cx, cy, r + 0.9, (r + 0.9) * 0.42));
        g.setColor(new Color(fill));
        g.fill(starPath(cx, cy, r, r * 0.42));
        g.dispose();
    }

    static void starPolygon(Graphics2D g, double cx, double cy, double r, double inner, Color c) {
        g.setColor(c);
        g.fill(starPath(cx, cy, r, inner));
    }

    static Path2D starPath(double cx, double cy, double r, double inner) {
        Path2D p = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double rad = (i % 2 == 0) ? r : inner;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double x = cx + Math.cos(a) * rad;
            double y = cy + Math.sin(a) * rad;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        p.closePath();
        return p;
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    static void save(BufferedImage img, String path) throws IOException {
        ImageIO.write(img, "png", new File(path));
    }
}
