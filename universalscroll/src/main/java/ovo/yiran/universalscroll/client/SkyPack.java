package ovo.yiran.universalscroll.client;

import ovo.yiran.universalscroll.logic.SkyScreenSpec;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * 天幕片源包（TSS2）：一份可以被天幕直接播放的「已编码帧序列」。
 * <p>
 * 格式（小端，与历史 frames.bin 完全一致，旧文件可以直接当外部片源使用）：
 * <pre>
 * int magic = 0x54535332 ("TSS2")
 * int width, height, frameCount, fps
 * int frameCount + 1 个绝对偏移（指向文件内的 JPEG 数据）
 * byte[] JPEG 数据 ...
 * </pre>
 * 文件来源有两种：随包内置的一份（读进内存），以及配置目录下的 {@code *.tss2}（按需随机读取）。
 * 外部片源用 FileChannel 逐帧读，不把整包读进堆，也不做 mmap —— Windows 上 mmap 会把文件锁住，
 * 玩家就没法在游戏运行时替换片源了。
 */
public final class SkyPack implements Closeable {
    public static final int MAGIC = 0x54535332;
    /** 帧数上限：12 fps 下 36000 帧 ≈ 50 分钟，足够一部长片。 */
    public static final int MAX_FRAMES = 36000;
    /** 单帧上限：960×510 JPEG 正常在 100 KB 内，超过这个尺寸基本可以判定包已损坏。 */
    private static final int MAX_FRAME_BYTES = 4 * 1024 * 1024;

    private final String id;
    private final byte[] memory;
    private final FileChannel channel;
    private final int[] offsets;
    private final int frames;
    private final int fps;
    private final int width;
    private final int height;

    private SkyPack(String id, byte[] memory, FileChannel channel, int[] offsets,
                    int frames, int fps, int width, int height) {
        this.id = id;
        this.memory = memory;
        this.channel = channel;
        this.offsets = offsets;
        this.frames = frames;
        this.fps = fps;
        this.width = width;
        this.height = height;
    }

    public static SkyPack fromBytes(String id, byte[] all) throws IOException {
        ByteBuffer head = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
        Header header = readHeader(id, head, all.length);
        return new SkyPack(id, all, null, header.offsets, header.frames, header.fps,
                header.width, header.height);
    }

    public static SkyPack open(String id, Path file) throws IOException {
        long size = Files.size(file);
        if (size > Integer.MAX_VALUE) {
            throw new IOException("片源过大：" + size + " 字节");
        }
        FileChannel channel = FileChannel.open(file, StandardOpenOption.READ);
        try {
            // 头里的偏移表最长 36001 个 int，读前 32 字节拿到帧数后再补齐。
            ByteBuffer head = ByteBuffer.allocate(32).order(ByteOrder.LITTLE_ENDIAN);
            readFully(channel, head, 0);
            head.flip();
            int magic = head.getInt();
            int width = head.getInt();
            int height = head.getInt();
            int frames = head.getInt();
            int fps = head.getInt();
            validate(id, magic, width, height, frames, fps, size);
            int tableBytes = (frames + 1) * 4;
            ByteBuffer table = ByteBuffer.allocate(tableBytes).order(ByteOrder.LITTLE_ENDIAN);
            readFully(channel, table, 20);
            table.flip();
            int[] offsets = new int[frames + 1];
            for (int i = 0; i <= frames; i++) {
                offsets[i] = table.getInt();
            }
            validateOffsets(id, offsets, (int) size);
            return new SkyPack(id, null, channel, offsets, frames, fps, width, height);
        } catch (IOException | RuntimeException e) {
            channel.close();
            throw e;
        }
    }

    private static Header readHeader(String id, ByteBuffer in, int size) throws IOException {
        if (size < 20) {
            throw new IOException("片源过短：" + size + " 字节");
        }
        int magic = in.getInt();
        int width = in.getInt();
        int height = in.getInt();
        int frames = in.getInt();
        int fps = in.getInt();
        validate(id, magic, width, height, frames, fps, size);
        int[] offsets = new int[frames + 1];
        for (int i = 0; i <= frames; i++) {
            offsets[i] = in.getInt();
        }
        validateOffsets(id, offsets, size);
        return new Header(offsets, frames, fps, width, height);
    }

    private static void validate(String id, int magic, int width, int height,
                                 int frames, int fps, long size) throws IOException {
        if (magic != MAGIC) {
            throw new IOException("片源 " + id + " 不是 TSS2：magic=0x" + Integer.toHexString(magic));
        }
        if (width != SkyScreenSpec.TEX_W || height != SkyScreenSpec.TEX_H) {
            throw new IOException("片源 " + id + " 分辨率必须是 " + SkyScreenSpec.TEX_W + "x"
                    + SkyScreenSpec.TEX_H + "，实际 " + width + "x" + height);
        }
        if (frames <= 0 || frames > MAX_FRAMES) {
            throw new IOException("片源 " + id + " 帧数非法：" + frames);
        }
        if (fps <= 0 || fps > 60) {
            throw new IOException("片源 " + id + " 帧率非法：" + fps);
        }
        if (size < 20L + (frames + 1) * 4L) {
            throw new IOException("片源 " + id + " 偏移表越界");
        }
    }

    private static void validateOffsets(String id, int[] offsets, int size) throws IOException {
        if (offsets[0] < 20 + offsets.length * 4 - 4) {
            throw new IOException("片源 " + id + " 偏移表起点异常：" + offsets[0]);
        }
        for (int i = 0; i < offsets.length; i++) {
            if (offsets[i] < 0 || offsets[i] > size) {
                throw new IOException("片源 " + id + " 偏移越界：" + offsets[i]);
            }
            if (i > 0 && offsets[i] < offsets[i - 1]) {
                throw new IOException("片源 " + id + " 偏移未递增：" + i);
            }
            if (i > 0 && offsets[i] - offsets[i - 1] > MAX_FRAME_BYTES) {
                throw new IOException("片源 " + id + " 第 " + (i - 1) + " 帧过大");
            }
        }
        if (offsets[offsets.length - 1] != size) {
            throw new IOException("片源 " + id + " 长度与偏移表不符：end=" + offsets[offsets.length - 1]
                    + " file=" + size);
        }
    }

    private static void readFully(FileChannel channel, ByteBuffer buffer, long position) throws IOException {
        long pos = position;
        while (buffer.hasRemaining()) {
            int read = channel.read(buffer, pos);
            if (read < 0) {
                throw new IOException("片源被截断");
            }
            pos += read;
        }
    }

    public String id() {
        return id;
    }

    public int frames() {
        return frames;
    }

    public int fps() {
        return fps;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** 全片时长（tick）：帧数 / 帧率折算成 20 tps。 */
    public int durationTicks() {
        return Math.max(20, Math.round(frames * 20.0F / fps));
    }

    public String durationLabel() {
        float seconds = frames / (float) fps;
        return String.format(java.util.Locale.ROOT, "%.1f 秒", seconds);
    }

    /** 取某一帧的 JPEG 数据流；索引越界时按循环取模。 */
    public InputStream frameStream(int frame) throws IOException {
        int idx = Math.floorMod(frame, frames);
        int start = offsets[idx];
        int length = offsets[idx + 1] - start;
        byte[] bytes = new byte[length];
        if (memory != null) {
            System.arraycopy(memory, start, bytes, 0, length);
        } else {
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            readFully(channel, buffer, start);
        }
        return new ByteArrayInputStream(bytes);
    }

    @Override
    public void close() throws IOException {
        if (channel != null) {
            channel.close();
        }
    }

    @Override
    public String toString() {
        return "SkyPack[" + id + " " + width + "x" + height + " " + frames + "帧 " + fps + "fps]";
    }

    private record Header(int[] offsets, int frames, int fps, int width, int height) {
    }

    /** 供外部工具写包时复用：把一帧 JPEG 的字节长度限制与文件头拼装规则集中在这里。 */
    public static byte[] writeHeader(int frameCount, int fps, int[] offsets) {
        ByteBuffer buffer = ByteBuffer.allocate(20 + (frameCount + 1) * 4).order(ByteOrder.LITTLE_ENDIAN);
        buffer.putInt(MAGIC);
        buffer.putInt(SkyScreenSpec.TEX_W);
        buffer.putInt(SkyScreenSpec.TEX_H);
        buffer.putInt(frameCount);
        buffer.putInt(fps);
        for (int i = 0; i <= frameCount; i++) {
            buffer.putInt(offsets[i]);
        }
        return buffer.array();
    }

    /** 片源 id 只允许这些字符，避免被拿去做路径穿越。 */
    public static String sanitizeId(String raw) {
        if (raw == null) {
            return "builtin";
        }
        String cleaned = raw.trim().toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9_.-]", "_");
        if (cleaned.length() > 48) {
            cleaned = cleaned.substring(0, 48);
        }
        return cleaned.isEmpty() ? "builtin" : cleaned;
    }

    static String readText(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
