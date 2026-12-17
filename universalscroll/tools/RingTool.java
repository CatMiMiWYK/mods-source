import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 红星演出「环绕粒子 + 词句分镜」的离线示意预览（纯手绘，不进 jar）。
 * 左边俯视：玩家、内环、外环带、穹顶、字阵与船/碣石的位置。
 * 右边侧视：地面、雨幕、浪墙、字阵高度、星点穹顶。
 */
public final class RingTool {

    static final String PREVIEW = "D:/mod移植/2026-11-13/addons/universalscroll/art/preview";
    static final int RED = 0xE0342A, ORANGE = 0xF06A22, GOLD = 0xF2C24A,
            FOAM = 0xEAF2F6, INK = 0xFFF2DF, DARK = 0x101418;

    public static void main(String[] args) throws Exception {
        new File(PREVIEW).mkdirs();
        int w = 1180, h = 780;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x0C0E16));
        g.fillRect(0, 0, w, h);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 22));
        g.setColor(new Color(0xF2E6C8));
        g.drawString("红星演出 · 环绕粒子与词句分镜（离线示意）", 32, 44);

        topDown(g, 40, 80, 480);
        sideView(g, 580, 80, 560, 460);
        legend(g, 40, 620);

        g.dispose();
        ImageIO.write(img, "png", new File(PREVIEW + "/red_star_ring_preview.png"));
        System.out.println("ring preview done");
    }

    /** 俯视：每格 10px，中心为玩家。 */
    static void topDown(Graphics2D g, int ox, int oy, int size) {
        int cx = ox + size / 2, cy = oy + size / 2 + 45;
        double s = 6.5D;
        g.setColor(new Color(0x161A24));
        g.fillRect(ox, oy, size, size);
        g.setColor(new Color(0x2A2F3C));
        g.drawRect(ox, oy, size, size);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        g.setColor(new Color(0xB9AE93));
        g.drawString("俯视：环绕带 / 场景位置", ox + 10, oy + 22);

        // 半径参考圈
        g.setColor(new Color(0x252B38));
        for (int r : new int[]{5, 10, 15, 20}) {
            int rr = (int) (r * s);
            g.drawOval(cx - rr, cy - rr, rr * 2, rr * 2);
        }

        // 字阵（前方 34 格，宽约 37.5 格）
        g.setColor(new Color(0x3B4252));
        g.fillRect((int) (cx - 19 * s), (int) (cy - 36 * s), (int) (38 * s), (int) (4 * s));
        g.setColor(new Color(INK));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("字阵", (int) (cx - 19 * s) + 4, (int) (cy - 34 * s) + 2);

        // 内环：大而稀
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6.0D;
            dot(g, cx + Math.cos(a) * 5.4 * s, cy + Math.sin(a) * 5.4 * s,
                    i % 3 == 0 ? GOLD : RED, 6);
        }
        // 外环带：小而密
        for (int i = 0; i < 46; i++) {
            double a = i * Math.PI * 2.0D / 46.0D;
            double r = 15.0D + (i % 4) * 1.7D;
            int col = i % 3 == 0 ? ORANGE : (i % 2 == 0 ? RED : GOLD);
            dot(g, cx + Math.cos(a) * r * s, cy + Math.sin(a) * r * s, col, 3);
        }
        // 穹顶星点
        for (int i = 0; i < 26; i++) {
            double a = i * 2.399D;
            double r = 4.0D + (i % 5) * 1.8D;
            dot(g, cx + Math.cos(a) * r * s, cy + Math.sin(a) * r * s, i % 4 == 0 ? GOLD : RED, 2);
        }
        // 船与碣石
        for (int b = 0; b < 3; b++) {
            double lateral = (b - 1) * 17.0D + (b % 2 == 0 ? 3.5D : -2.5D);
            double fwd = 19.0D + (b % 3) * 3.5D;
            g.setColor(new Color(0x596272));
            g.fillRect((int) (cx + lateral * s - 4), (int) (cy - fwd * s - 2), 9, 4);
        }
        g.setColor(new Color(0x4A5262));
        g.fillRect((int) (cx - 16 * s - 30), (int) (cy - 14 * s - 12), 34, 24);
        g.setColor(new Color(0xC9B77E));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("碣石", (int) (cx - 16 * s - 26), (int) (cy - 14 * s) + 4);

        // 玩家
        g.setColor(new Color(0xE8EDF5));
        g.fillOval(cx - 5, cy - 5, 10, 10);
        g.setColor(new Color(0x8C949B));
        g.drawString("玩家", cx + 10, cy + 5);
    }

    /** 侧视：地面线、玩家、雨幕、浪墙、字阵、穹顶。 */
    static void sideView(Graphics2D g, int ox, int oy, int w, int h) {
        int groundY = oy + h - 70;
        g.setColor(new Color(0x161A24));
        g.fillRect(ox, oy, w, h);
        g.setColor(new Color(0x2A2F3C));
        g.drawRect(ox, oy, w, h);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        g.setColor(new Color(0xB9AE93));
        g.drawString("侧视：高度层次（雨幕 / 浪墙 / 字阵 / 穹顶）", ox + 10, oy + 22);

        double s = 9.0D;                 // 每格像素
        int px = ox + 90;                // 玩家 x
        g.setColor(new Color(0x39404E));
        g.drawLine(ox + 10, groundY, ox + w - 10, groundY);

        // 玩家
        g.setColor(new Color(0xDCE3EC));
        g.fillRect(px - 4, groundY - 18, 8, 18);

        // 雨幕（斜向）
        g.setStroke(new BasicStroke(1.4F));
        for (int i = 0; i < 34; i++) {
            double rx = px - 70 + (i * 37 % 220);
            double ry = groundY - 90 - (i * 53 % 90);
            g.setColor(new Color(0x7FA6C8));
            g.drawLine((int) rx, (int) ry, (int) (rx + 6), (int) (ry + 26));
        }

        // 浪墙
        for (int i = 0; i < 14; i++) {
            double a = i / 13.0D;
            double x = px - 80 + a * 180;
            double hh = 16 + 14 * Math.sin(a * Math.PI * 2.0D) * 0.5D + 10;
            g.setColor(new Color(0xDFE9F2, false));
            g.setColor(new Color(224, 236, 245, 150));
            g.fillOval((int) (x - 8), (int) (groundY - hh - 8), 18, 16);
        }
        // 浪尖碎沫
        for (int i = 0; i < 16; i++) {
            dot(g, px - 82 + (i * 29 % 180), groundY - 34 - (i * 17 % 22), FOAM, 2);
        }

        // 内环星火（地面上的一圈，用几个点表示）
        for (int i = 0; i < 7; i++) {
            dot(g, px - 60 + i * 20, groundY - 3, i % 3 == 0 ? GOLD : RED, 5);
        }

        // 外环带（左右两侧的竖直带）
        for (int i = 0; i < 26; i++) {
            int side = i % 2 == 0 ? -1 : 1;
            double x = px + side * (150 + (i % 4) * 14);
            double y = groundY - 8 - (i % 9) * 11;
            int col = i % 3 == 0 ? ORANGE : (i % 2 == 0 ? RED : GOLD);
            dot(g, x, y, col, 3);
        }

        // 字阵（前方 34 格）
        int pageX = (int) (px + 34 * s);
        g.setColor(new Color(0x3B4252));
        g.fillRect(pageX, groundY - (int) (20 * s), 10, (int) (27 * s));
        g.setColor(new Color(INK));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("字阵 34 格", pageX - 10, groundY - (int) (20 * s) - 8);

        // 穹顶星点
        for (int i = 0; i < 16; i++) {
            double x = px - 90 + (i * 43 % 260);
            double y = groundY - 120 - (i * 31 % 70);
            dot(g, x, y, i % 4 == 0 ? GOLD : RED, 2);
        }

        // 水平尺寸标注
        g.setColor(new Color(0x6E7688));
        g.drawLine(px, groundY + 26, pageX, groundY + 26);
        g.drawString("← 34 格 →", px + 110, groundY + 22);
        g.drawString("半径 15~21 格", px + 160, groundY - 150);
    }

    static void legend(Graphics2D g, int ox, int oy) {
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        String[] labels = {
                "内环：脚下星火环带，半径约 5 格，粒子大而稀",
                "外环：半径十几到二十几格，粒子小而密，缓慢反向旋转",
                "穹顶：头顶稀疏星点，字阵出现后向下收拢",
                "颜色：正红 E0342A / 暖橙 F06A22 / 金色高光 F2C24A",
                "场景：雨幕 → 浪墙 → 打鱼船 → 碣石金字 → 秋风 → 汇成红星"
        };
        int[] cols = {RED, ORANGE, GOLD, FOAM, INK};
        for (int i = 0; i < labels.length; i++) {
            g.setColor(new Color(cols[i]));
            g.fillOval(ox, oy + i * 26 - 8, 8, 8);
            g.setColor(new Color(0xB9AE93));
            g.drawString(labels[i], ox + 18, oy + i * 26);
        }
    }

    static void dot(Graphics2D g, double x, double y, int rgb, int size) {
        g.setColor(new Color(rgb));
        g.fillOval((int) Math.round(x - size / 2.0D), (int) Math.round(y - size / 2.0D), size, size);
    }
}
