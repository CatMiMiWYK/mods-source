package ovo.yiran.universalscroll.logic;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 《浪淘沙·北戴河》字形表。
 * <p>
 * 字形顺序由 {@code tools/RedArmyTool} 生成到 {@code assets/universalscroll/particle/glyph_order.txt}，
 * 运行时直接读取该文件，保证图集与序号永远一致。
 */
public final class InkGlyphs {
    private InkGlyphs() {
    }

    public static final String TITLE = "浪淘沙·北戴河";
    public static final String AUTHOR = "毛泽东";
    public static final String POEM =
            "大雨落幽燕，白浪滔天，秦皇岛外打鱼船。一片汪洋都不见，知向谁边？"
                    + "往事越千年，魏武挥鞭，东临碣石有遗篇。萧瑟秋风今又是，换了人间。";
    public static final char SEAL = '印';
    public static final char STAR = '★';

    private static final String ORDER = loadOrder("/assets/universalscroll/particle/glyph_order.txt");
    private static final String WALL_ORDER = loadOrder("/assets/universalscroll/particle/calligraphy_order.txt");

    private static String loadOrder(String path) {
        try (InputStream in = InkGlyphs.class.getResourceAsStream(path)) {
            if (in != null) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    public static int index(char c) {
        int i = ORDER.indexOf(c);
        return i < 0 ? 0 : i;
    }

    /** 草书图集（8x8 格）中的字形序号。 */
    public static int wallIndex(char c) {
        int i = WALL_ORDER.indexOf(c);
        return i < 0 ? 0 : i;
    }

    /** 字墙取字用：正文里随机取一个非标点字。 */
    public static String wallText() {
        return WALL_ORDER;
    }
}
