package ovo.yiran.universalscroll.client;

import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Stream;

/**
 * 天幕片源注册表：内置片源 + 本地 {@code *.tss2} + 配置里的远程直链。
 * <p>
 * 只有「已经就绪」的片源才允许开演：远程片源在预览态选中时就开始下载，HUD 会显示进度；
 * 还没下完就确认开演会被拦下，绝不会拿一块黑幕对付观众。
 * <p>
 * 内存策略：内置片源读进堆（21 MB，一次），外部片源只保留偏移表，逐帧用 FileChannel 读取，
 * 因此放十几部片子也不会把堆撑爆。
 */
public final class SkyClips {
    private SkyClips() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");
    public static final String BUILTIN = "builtin";
    private static final String BUILTIN_PATH = "/assets/universalscroll/sky_screen/frames.bin";
    private static final long RESCAN_INTERVAL_MS = 2000L;

    private static final Map<String, SkyPack> LOADED = new ConcurrentHashMap<>();
    private static final Set<String> LOADING = ConcurrentHashMap.newKeySet();
    private static final Map<String, String> ERRORS = new ConcurrentHashMap<>();
    /** 本地文件片源：id -> 文件。 */
    private static final Map<String, Path> LOCAL = new ConcurrentHashMap<>();
    /** 远程片源：id -> URL（下载后落到 cache 目录）。 */
    private static final Map<String, String> REMOTE = new ConcurrentHashMap<>();
    private static final ExecutorService WORKER = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "universalscroll-sky-loader");
        t.setDaemon(true);
        return t;
    });
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static volatile long lastScan;
    private static volatile boolean scanned;

    public static Path directory() {
        String raw = ClientConfig.videoDir();
        Path path = Path.of(raw);
        if (!path.isAbsolute()) {
            path = FMLPaths.GAMEDIR.get().resolve(path);
        }
        return path;
    }

    public static Path cacheDirectory() {
        return directory().resolve("cache");
    }

    /** 扫描目录与配置；距上次扫描不足 2 秒时直接返回，避免每 tick 打盘。 */
    public static synchronized void refresh() {
        long now = System.currentTimeMillis();
        if (scanned && now - lastScan < RESCAN_INTERVAL_MS) {
            return;
        }
        scanned = true;
        lastScan = now;
        LOCAL.clear();
        REMOTE.clear();
        try {
            Files.createDirectories(directory());
        } catch (IOException e) {
            LOGGER.warn("[universalscroll] 片源目录创建失败：{}", directory(), e);
        }
        scanLocal(directory());
        scanLocal(cacheDirectory());
        for (String raw : ClientConfig.REMOTE_SOURCES.get()) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String url = raw.trim();
            String id = SkyPack.sanitizeId(idFromUrl(url));
            if (id.equals(BUILTIN)) {
                continue;
            }
            REMOTE.putIfAbsent(id, url);
        }
        LOGGER.info("[universalscroll] 片源扫描完成：本地 {} 个，远程 {} 个，目录 {}",
                LOCAL.size(), REMOTE.size(), directory());
    }

    private static void scanLocal(Path dir) {
        if (!Files.isDirectory(dir)) {
            return;
        }
        try (Stream<Path> files = Files.list(dir)) {
            files.filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".tss2"))
                    .forEach(p -> {
                        String name = p.getFileName().toString();
                        String id = SkyPack.sanitizeId(name.substring(0, name.length() - 5));
                        LOCAL.put(id, p);
                    });
        } catch (IOException e) {
            LOGGER.warn("[universalscroll] 片源目录读取失败：{}", dir, e);
        }
    }

    private static String idFromUrl(String url) {
        String path = url;
        int q = path.indexOf('?');
        if (q >= 0) {
            path = path.substring(0, q);
        }
        int slash = path.lastIndexOf('/');
        if (slash >= 0) {
            path = path.substring(slash + 1);
        }
        String name = path.endsWith(".tss2") ? path.substring(0, path.length() - 5) : path;
        if (name.isBlank()) {
            name = "remote_" + Integer.toHexString(url.hashCode());
        }
        return name;
    }

    /** 全部可选片源，内置永远排第一。 */
    public static List<String> ids() {
        refresh();
        List<String> out = new ArrayList<>();
        out.add(BUILTIN);
        List<String> local = new ArrayList<>(LOCAL.keySet());
        local.sort(Comparator.naturalOrder());
        out.addAll(local);
        List<String> remote = new ArrayList<>(REMOTE.keySet());
        remote.removeAll(LOCAL.keySet());
        remote.remove(BUILTIN);
        remote.sort(Comparator.naturalOrder());
        out.addAll(remote);
        return out;
    }

    public static boolean exists(String id) {
        refresh();
        return BUILTIN.equals(id) || LOCAL.containsKey(id) || REMOTE.containsKey(id);
    }

    public static SkyPack get(String id) {
        if (id == null) {
            return null;
        }
        SkyPack pack = LOADED.get(id);
        if (pack != null) {
            return pack;
        }
        ensure(id);
        return LOADED.get(id);
    }

    /** 触发异步加载；内置片源同步完成（本来就是从 jar 里读一次）。 */
    public static void ensure(String id) {
        if (id == null) {
            return;
        }
        refresh();
        String clean = SkyPack.sanitizeId(id);
        if (LOADED.containsKey(clean) || LOADING.contains(clean) || ERRORS.containsKey(clean)) {
            return;
        }
        if (BUILTIN.equals(clean)) {
            LOADING.add(clean);
            WORKER.submit(() -> loadBuiltin(clean));
            return;
        }
        Path local = LOCAL.get(clean);
        if (local != null) {
            LOADING.add(clean);
            WORKER.submit(() -> loadLocal(clean, local));
            return;
        }
        String url = REMOTE.get(clean);
        if (url != null) {
            LOADING.add(clean);
            WORKER.submit(() -> loadRemote(clean, url));
        }
    }

    private static void loadBuiltin(String id) {
        try (InputStream raw = SkyClips.class.getResourceAsStream(BUILTIN_PATH)) {
            if (raw == null) {
                fail(id, "内置片源 " + BUILTIN_PATH + " 缺失");
                return;
            }
            SkyPack pack = SkyPack.fromBytes(id, raw.readAllBytes());
            LOADED.put(id, pack);
            ERRORS.remove(id);
            LOGGER.info("[universalscroll] 内置片源就绪 {} {}", id, pack);
        } catch (Exception e) {
            fail(id, "内置片源解析失败：" + e.getMessage());
        } finally {
            LOADING.remove(id);
        }
    }

    private static void loadLocal(String id, Path file) {
        try {
            long size = Files.size(file);
            if (size > ClientConfig.maxPackBytes()) {
                fail(id, "片源 " + (size / (1024 * 1024)) + " MB 超过上限 "
                        + (ClientConfig.maxPackBytes() / (1024 * 1024)) + " MB");
                return;
            }
            SkyPack pack = SkyPack.open(id, file);
            LOADED.put(id, pack);
            ERRORS.remove(id);
            LOGGER.info("[universalscroll] 本地片源就绪 {} {}", id, pack);
        } catch (Exception e) {
            fail(id, "片源 " + file.getFileName() + " 无法读取：" + e.getMessage());
        } finally {
            LOADING.remove(id);
        }
    }

    private static void loadRemote(String id, String url) {
        Path target = cacheDirectory().resolve(id + ".tss2");
        Path temp = cacheDirectory().resolve(id + ".tss2.part");
        int limit = ClientConfig.maxDownloadBytes();
        try {
            Files.createDirectories(cacheDirectory());
            if (Files.isRegularFile(target) && Files.size(target) > 20) {
                SkyPack pack = SkyPack.open(id, target);
                LOADED.put(id, pack);
                ERRORS.remove(id);
                LOGGER.info("[universalscroll] 远程片源命中缓存 {} {}", id, pack);
                return;
            }
            LOGGER.info("[universalscroll] 开始下载片源 {} <- {}", id, url);
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofMinutes(10))
                    .GET()
                    .build();
            HttpResponse<InputStream> response = HTTP.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() != 200) {
                fail(id, "下载失败 HTTP " + response.statusCode());
                return;
            }
            long written = 0L;
            try (InputStream in = response.body();
                 OutputStream out = Files.newOutputStream(temp)) {
                byte[] buffer = new byte[64 * 1024];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    written += read;
                    if (written > limit) {
                        throw new IOException("超过下载上限 " + (limit / (1024 * 1024)) + " MB");
                    }
                    out.write(buffer, 0, read);
                }
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            SkyPack pack = SkyPack.open(id, target);
            LOADED.put(id, pack);
            ERRORS.remove(id);
            LOCAL.put(id, target);
            LOGGER.info("[universalscroll] 远程片源就绪 {} {} 共 {} KB", id, pack, written / 1024);
        } catch (Exception e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
            }
            fail(id, "远程片源 " + id + " 下载/解析失败：" + e.getMessage());
        } finally {
            LOADING.remove(id);
        }
    }

    private static void fail(String id, String message) {
        ERRORS.put(id, message);
        LOGGER.warn("[universalscroll] {}", message);
    }

    /** 片源状态：READY / LOADING / MISSING / FAILED。 */
    public static String status(String id) {
        if (id == null) {
            return "MISSING";
        }
        String clean = SkyPack.sanitizeId(id);
        if (LOADED.containsKey(clean)) {
            return "READY";
        }
        if (LOADING.contains(clean)) {
            return "LOADING";
        }
        if (ERRORS.containsKey(clean)) {
            return "FAILED";
        }
        return exists(clean) ? "PENDING" : "MISSING";
    }

    public static String error(String id) {
        return ERRORS.get(SkyPack.sanitizeId(id));
    }

    /** 用于 HUD/聊天的可读描述。 */
    public static String describe(String id) {
        String clean = SkyPack.sanitizeId(id);
        SkyPack pack = LOADED.get(clean);
        if (pack != null) {
            return String.format(Locale.ROOT, "%s（%d 帧 / %s）", clean, pack.frames(), pack.durationLabel());
        }
        String state = status(clean);
        return switch (state) {
            case "LOADING" -> clean + "（下载/解析中…）";
            case "FAILED" -> clean + "（失败：" + error(clean) + "）";
            case "MISSING" -> clean + "（本地缺失）";
            default -> clean + "（加载中…）";
        };
    }

    /** 重新扫描目录：释放外部片源句柄（文件可能已被替换），内置片源保留。 */
    public static synchronized void reload() {
        scanned = false;
        lastScan = 0L;
        ERRORS.clear();
        for (String id : new ArrayList<>(LOADED.keySet())) {
            if (BUILTIN.equals(id)) {
                continue;
            }
            SkyPack pack = LOADED.remove(id);
            if (pack != null) {
                try {
                    pack.close();
                } catch (IOException ignored) {
                }
            }
        }
        LOCAL.clear();
        REMOTE.clear();
        refresh();
    }

    /** 片源被删除/替换后释放已解析的句柄。 */
    public static void unload(String id) {
        SkyPack pack = LOADED.remove(SkyPack.sanitizeId(id));
        if (pack != null) {
            try {
                pack.close();
            } catch (IOException ignored) {
            }
        }
    }

    /** 调试用：id -> 来源描述。 */
    public static Map<String, String> sources() {
        refresh();
        Map<String, String> out = new LinkedHashMap<>();
        out.put(BUILTIN, "jar");
        LOCAL.forEach((id, path) -> out.put(id, path.toString()));
        REMOTE.forEach((id, url) -> out.putIfAbsent(id, url));
        return out;
    }
}
