package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * 把任意可以被 ffmpeg 读取的视频（本地文件或 http(s) 直链）转成天幕片源包。
 * <p>
 * 做的是「一次性离线转码」而不是边解码边播放：产出的是普通 {@code .tss2}，可以复用、可以发给别人，
 * 播放端因此只有一条解码路径。转码在后台线程跑，期间主线程只收到聊天栏进度提示。
 * <p>
 * 输出规格固定为 960×510 / 12 fps / MJPEG（保持比例、黑边填充），
 * 与天幕纹理逐像素对齐，不做二次缩放。
 */
public final class SkyConverter {
    private SkyConverter() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "universalscroll-sky-convert");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean running;

    public static boolean isRunning() {
        return running;
    }

    /** 立即返回；结果通过聊天栏告知玩家。 */
    public static void convert(String rawName, String source) {
        if (running) {
            message(Component.literal("§c[天幕] 已有一个转码任务在跑，等它结束再试。"));
            return;
        }
        String name = SkyPack.sanitizeId(rawName);
        if (name.equals(SkyClips.BUILTIN)) {
            message(Component.literal("§c[天幕] 片源名不能叫 builtin。"));
            return;
        }
        if (source == null || source.isBlank()) {
            message(Component.literal("§c[天幕] 要给出视频路径或 URL。"));
            return;
        }
        running = true;
        WORKER.submit(() -> {
            try {
                run(name, source.trim());
            } catch (Exception e) {
                LOGGER.error("[universalscroll] 片源转码失败", e);
                message(Component.literal("§c[天幕] 转码失败：" + e.getMessage()));
            } finally {
                running = false;
            }
        });
    }

    private static void run(String name, String source) throws Exception {
        Path dir = SkyClips.directory();
        Files.createDirectories(dir);
        Path temp = dir.resolve(".convert-" + name);
        deleteTree(temp);
        Files.createDirectories(temp);
        Path log = temp.resolve("ffmpeg.log");

        String filter = "scale=" + OUT_W + ":" + OUT_H
                + ":force_original_aspect_ratio=decrease,"
                + "pad=" + OUT_W + ":" + OUT_H + ":(ow-iw)/2:(oh-ih)/2:color=black,"
                + "fps=" + OUT_FPS;
        List<String> command = new ArrayList<>();
        command.add(ClientConfig.ffmpegPath());
        command.add("-hide_banner");
        command.add("-nostdin");
        command.add("-loglevel");
        command.add("error");
        command.add("-y");
        command.add("-i");
        command.add(source);
        command.add("-an");
        command.add("-vf");
        command.add(filter);
        command.add("-c:v");
        command.add("mjpeg");
        command.add("-q:v");
        command.add("4");
        command.add("-f");
        command.add("image2");
        command.add(temp.resolve("f%06d.jpg").toString());

        message(Component.literal("§e[天幕] 开始转码 " + name + "，输出 " + OUT_W + "×"
                + OUT_H + " / " + OUT_FPS + " fps，请稍候…"));
        LOGGER.info("[universalscroll] ffmpeg 转码：{}", String.join(" ", command));

        Process process;
        try {
            process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(log.toFile())
                    .start();
        } catch (IOException e) {
            throw new IOException("启动 ffmpeg 失败（检查配置里的 ffmpeg_path）：" + e.getMessage(), e);
        }
        boolean finished = process.waitFor(ClientConfig.CONVERT_TIMEOUT_SECONDS.get(), TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IOException("ffmpeg 超时（" + ClientConfig.CONVERT_TIMEOUT_SECONDS.get() + " 秒）");
        }
        if (process.exitValue() != 0) {
            throw new IOException("ffmpeg 退出码 " + process.exitValue() + "：" + tail(log));
        }

        List<Path> frames;
        try (Stream<Path> files = Files.list(temp)) {
            frames = files.filter(p -> p.getFileName().toString().startsWith("f")
                            && p.getFileName().toString().endsWith(".jpg"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        }
        if (frames.isEmpty()) {
            throw new IOException("没有产出任何帧，源文件可能不是视频");
        }
        if (frames.size() > SkyPack.MAX_FRAMES) {
            throw new IOException("帧数 " + frames.size() + " 超过上限 " + SkyPack.MAX_FRAMES
                    + "（约 " + (SkyPack.MAX_FRAMES / OUT_FPS / 60) + " 分钟）");
        }

        int headerSize = 20 + (frames.size() + 1) * 4;
        int[] offsets = new int[frames.size() + 1];
        offsets[0] = headerSize;
        long total = headerSize;
        for (int i = 0; i < frames.size(); i++) {
            total += Files.size(frames.get(i));
            if (total > ClientConfig.maxPackBytes()) {
                throw new IOException("成片 " + (total / (1024 * 1024)) + " MB 超过上限 "
                        + (ClientConfig.maxPackBytes() / (1024 * 1024)) + " MB");
            }
            offsets[i + 1] = (int) total;
        }

        Path target = dir.resolve(name + ".tss2");
        Path part = dir.resolve(name + ".tss2.part");
        try (OutputStream raw = Files.newOutputStream(part);
             BufferedOutputStream out = new BufferedOutputStream(raw, 256 * 1024)) {
            out.write(SkyPack.writeHeader(frames.size(), OUT_FPS, offsets));
            for (Path frame : frames) {
                Files.copy(frame, out);
            }
        }
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
        deleteTree(temp);
        SkyClips.reload();
        SkyClips.ensure(name);
        String seconds = String.format(Locale.ROOT, "%.1f", frames.size() / (float) OUT_FPS);
        message(Component.literal("§a[天幕] 片源 " + name + " 已生成：" + frames.size() + " 帧 / "
                + seconds + " 秒 → " + target));
        LOGGER.info("[universalscroll] 片源生成完成 {} {} 帧 {}", name, frames.size(), target);
    }

    private static String tail(Path log) {
        try {
            List<String> lines = Files.readAllLines(log);
            int from = Math.max(0, lines.size() - 3);
            return String.join(" | ", lines.subList(from, lines.size()));
        } catch (IOException e) {
            return "（无日志）";
        }
    }

    private static void deleteTree(Path root) {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }

    private static void message(Component text) {
        Minecraft.getInstance().execute(() -> {
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(text, false);
            }
        });
    }

    // 天幕纹理尺寸与帧率直接跟随规格，避免两处硬编码对不上。
    private static final int OUT_W = ovo.yiran.universalscroll.logic.SkyScreenSpec.TEX_W;
    private static final int OUT_H = ovo.yiran.universalscroll.logic.SkyScreenSpec.TEX_H;
    private static final int OUT_FPS = ovo.yiran.universalscroll.logic.SkyScreenSpec.FPS;
}
