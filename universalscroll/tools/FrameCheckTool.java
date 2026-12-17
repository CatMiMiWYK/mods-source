import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 帧数据对账：把 frames.bin 里的某一帧按运行时逻辑解码回 PNG，
 * 与 ffmpeg 直接降采样得到的同一帧并排，检查字节序、行列顺序与镜像。
 */
public final class FrameCheckTool {
    private static final int W = 64;
    private static final int H = 34;
    private static final int FRAME = 96; // 8.0 秒

    public static void main(String[] args) throws Exception {
        Path base = Path.of(args.length > 0 ? args[0] : ".");
        Path bin = base.resolve("src/main/resources/assets/universalscroll/sky_screen/frames.bin");
        Path raw = base.resolve("art/tmp/sky/frames64x34.rgb");

        short[] frame;
        int width;
        int height;
        int count;
        int fps;
        try (DataInputStream in = new DataInputStream(new FileInputStream(bin.toFile()))) {
            int magic = in.readInt();
            width = in.readInt();
            height = in.readInt();
            count = in.readInt();
            fps = in.readInt();
            if (magic != 0x54535331) {
                throw new IllegalStateException("magic mismatch");
            }
            int cell = width * height;
            in.skipNBytes((long) FRAME * cell * 2L);
            frame = new short[cell];
            for (int i = 0; i < cell; i++) {
                frame[i] = in.readShort();
            }
            System.out.println("header " + width + "x" + height + " frames=" + count + " fps=" + fps);
        }

        byte[] rawBytes = Files.readAllBytes(raw);
        int cellBytes = W * H * 3;
        int rawOffset = FRAME * cellBytes;

        int scale = 10;
        BufferedImage a = new BufferedImage(W * scale, H * scale, BufferedImage.TYPE_INT_RGB);
        BufferedImage b = new BufferedImage(W * scale, H * scale, BufferedImage.TYPE_INT_RGB);
        for (int row = 0; row < H; row++) {
            for (int col = 0; col < W; col++) {
                int i = row * W + col;
                // A：ffmpeg 直接降采样的原始 RGB（未调色）
                int r = rawBytes[rawOffset + i * 3] & 0xFF;
                int g = rawBytes[rawOffset + i * 3 + 1] & 0xFF;
                int bl = rawBytes[rawOffset + i * 3 + 2] & 0xFF;
                fill(a, col, row, scale, (r << 16) | (g << 8) | bl);

                // B：frames.bin 按运行时逻辑解码
                int v = frame[i] & 0xFFFF;
                int rr = ((v >> 11) & 31) * 255 / 31;
                int gg = ((v >> 5) & 63) * 255 / 63;
                int bb = (v & 31) * 255 / 31;
                fill(b, col, row, scale, (rr << 16) | (gg << 8) | bb);
            }
        }

        BufferedImage sheet = new BufferedImage(1440, 480, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0x0A0C10));
        g.fillRect(0, 0, 1440, 480);
        g.drawImage(a, 30, 90, null);
        g.drawImage(b, 750, 90, null);
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        g.setColor(new Color(0xF2F6FF));
        g.drawString("A · ffmpeg 原始 64×34（第 8.0 秒，未调色）", 30, 76);
        g.drawString("B · frames.bin 解码（同一帧，已调色）", 750, 76);
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g.setColor(new Color(0x9FB3CC));
        g.drawString("若 A/B 构图、行列、上下左右完全一致，说明字节序与 stride/翻转都正确；B 更亮是调色（gamma/饱和）所致", 30, 460);
        g.dispose();

        Path out = base.resolve("art/preview/frame_check.png");
        Files.createDirectories(out.getParent());
        ImageIO.write(sheet, "png", out.toFile());
        System.out.println("preview = " + out);
    }

    private static void fill(BufferedImage img, int col, int row, int scale, int rgb) {
        for (int y = 0; y < scale; y++) {
            for (int x = 0; x < scale; x++) {
                img.setRGB(col * scale + x, row * scale + y, rgb);
            }
        }
    }
}
