package ovo.yiran.universalscroll.client;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * 客户端配置：天幕片源的目录、远程片源列表与转码工具位置。
 * <p>
 * 只有在客户端需要，所以单独一份 CLIENT 配置；服务端连这个类都不会实例化。
 */
public final class ClientConfig {
    private ClientConfig() {
    }

    public static final ModConfigSpec SPEC;

    /** 本地片源目录（相对游戏目录或绝对路径），放 {@code *.tss2} 即可被识别。 */
    public static final ModConfigSpec.ConfigValue<String> VIDEO_DIR;
    /** 远程片源：填 TSS2 直链，文件名（去掉 .tss2）就是片源 id。 */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> REMOTE_SOURCES;
    /** ffmpeg 可执行文件：可以是 PATH 里的名字，也可以是绝对路径。 */
    public static final ModConfigSpec.ConfigValue<String> FFMPEG_PATH;
    /** 单个远程片源下载上限。 */
    public static final ModConfigSpec.IntValue MAX_DOWNLOAD_MB;
    /** 本地片源包大小上限，超过直接拒绝加载，避免误放的大文件把内存/磁盘吃满。 */
    public static final ModConfigSpec.IntValue MAX_PACK_MB;
    /** 单次 ffmpeg 转码超时（秒）。 */
    public static final ModConfigSpec.IntValue CONVERT_TIMEOUT_SECONDS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("天幕片源设置").push("skyscreen");
        VIDEO_DIR = builder
                .comment("本地片源目录。相对路径以游戏目录为基准，也可以写绝对路径。")
                .define("video_dir", "config/universalscroll/skyscreen");
        REMOTE_SOURCES = builder
                .comment("远程片源直链（TSS2 格式），例如 https://example.com/film.tss2",
                        "下载后会缓存到片源目录下的 cache/，之后离线可播；演出期间不产生任何流量。")
                .defineList("remote_sources", List.of(),
                        o -> o instanceof String s && !s.isBlank() && s.length() < 2048);
        FFMPEG_PATH = builder
                .comment("ffmpeg 可执行文件路径，供 /skyscreen convert 把任意视频转成 TSS2 片源。",
                        "没装 ffmpeg 时留空即可，只是无法使用 convert 子命令。")
                .define("ffmpeg_path", "ffmpeg");
        MAX_DOWNLOAD_MB = builder
                .comment("单个远程片源的最大下载体积（MB）。")
                .defineInRange("max_download_mb", 128, 8, 2048);
        MAX_PACK_MB = builder
                .comment("单个本地片源包的最大体积（MB）。")
                .defineInRange("max_pack_mb", 512, 16, 4096);
        CONVERT_TIMEOUT_SECONDS = builder
                .comment("单次 ffmpeg 转码的超时时间（秒）。")
                .defineInRange("convert_timeout_seconds", 2700, 60, 7200);
        builder.pop();
        SPEC = builder.build();
    }

    public static String videoDir() {
        return VIDEO_DIR.get();
    }

    public static String ffmpegPath() {
        return FFMPEG_PATH.get();
    }

    public static int maxDownloadBytes() {
        return MAX_DOWNLOAD_MB.get() * 1024 * 1024;
    }

    public static int maxPackBytes() {
        return MAX_PACK_MB.get() * 1024 * 1024;
    }
}
