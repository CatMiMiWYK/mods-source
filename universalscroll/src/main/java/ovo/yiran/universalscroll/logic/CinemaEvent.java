package ovo.yiran.universalscroll.logic;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Locale;

/**
 * 露天影院之夜：到点投票选片 → 全场统一开演 → 散场发纪念票。
 * <p>
 * 状态机每秒检查一次（不是每 tick），全部状态都是内存里的几个 Map，没有遍历方块、没有阻塞调用；
 * 投票只是往 {@code UUID→片源id} 写一条记录，玩家可以随时改票，票数统计在开演那一刻做一次。
 * <p>
 * 真正的放映复用玩家自己的天幕链路（{@link SkyScreenTrigger#broadcast}），
 * 所以活动幕布和玩家手工摆的幕布在客户端看来是同一套演出。
 */
public final class CinemaEvent {
    private CinemaEvent() {
    }

    public enum State {
        /** 没有活动。 */
        IDLE,
        /** 投票窗打开。 */
        VOTING,
        /** 正在放映。 */
        PLAYING
    }

    /** 服务端主线程每秒检查一次（20 tick）。 */
    private static final int CHECK_INTERVAL = 20;

    private static State state = State.IDLE;
    private static final Map<UUID, String> VOTES = new HashMap<>();
    private static long voteDeadline;
    private static long playEnd;
    private static ServerConfig.Film currentFilm;
    private static Vec3 screenCenter = Vec3.ZERO;
    private static ResourceKey<Level> screenDimension;
    private static long lastAutoDay = Long.MIN_VALUE;
    private static int counter;

    public static State state() {
        return state;
    }

    public static void tick(MinecraftServer server) {
        if (++counter % CHECK_INTERVAL != 0) {
            return;
        }
        if (!ServerConfig.CINEMA_ENABLED.get()) {
            if (state != State.IDLE) {
                state = State.IDLE;
                currentFilm = null;
                VOTES.clear();
            }
            return;
        }
        long now = now(server);
        switch (state) {
            case IDLE -> {
                if (ServerConfig.CINEMA_AUTO_START.get()) {
                    maybeAutoStart(server);
                }
            }
            case VOTING -> {
                if (now >= voteDeadline) {
                    finishVote(server);
                }
            }
            case PLAYING -> {
                if (now >= playEnd) {
                    endShow(server);
                }
            }
        }
    }

    private static long now(MinecraftServer server) {
        return server.overworld().getGameTime();
    }

    private static void maybeAutoStart(MinecraftServer server) {
        ServerLevel level = server.overworld();
        long dayTime = level.getDayTime();
        long day = dayTime / 24000L;
        long timeOfDay = dayTime % 24000L;
        int target = ServerConfig.CINEMA_AUTO_TIME.get();
        // 只在跨进目标时刻的那一小段里触发一次，避免一天里反复开活动。
        if (timeOfDay < target || timeOfDay > target + 20 || day == lastAutoDay) {
            return;
        }
        lastAutoDay = day;
        if (startVote(server, ServerConfig.CINEMA_VOTE_SECONDS.get())) {
            broadcast(server, Component.literal("§6[露天影院] 天黑了，投票开始！用 §f/cinema vote <序号> §6选片。"));
        }
    }

    /** 手动或自动开启投票；返回是否真的开了。 */
    public static boolean startVote(MinecraftServer server, int seconds) {
        List<ServerConfig.Film> films = ServerConfig.films();
        if (films.isEmpty()) {
            return false;
        }
        if (state == State.PLAYING) {
            return false;
        }
        state = State.VOTING;
        VOTES.clear();
        currentFilm = null;
        voteDeadline = now(server) + Math.max(10, seconds) * 20L;
        broadcast(server, Component.literal("§6[露天影院] 候选片单（" + seconds + " 秒内投票，可改票）："));
        int index = 1;
        for (ServerConfig.Film film : films) {
            broadcast(server, Component.literal("§7  " + (index++) + ". §f" + film.id()
                    + " §8(" + film.seconds() + " 秒)"));
        }
        return true;
    }

    /** 投票：支持序号（从 1 开始）或片源 id。 */
    public static Component vote(ServerPlayer player, String arg) {
        if (state != State.VOTING) {
            return Component.literal("§c[露天影院] 现在没有在投票。");
        }
        List<ServerConfig.Film> films = ServerConfig.films();
        String pick = resolve(films, arg);
        if (pick == null) {
            return Component.literal("§c[露天影院] 没有这个片子：" + arg);
        }
        VOTES.put(player.getUUID(), pick);
        return Component.literal("§a[露天影院] 你把票投给了 §f" + pick + "§a。");
    }

    private static String resolve(List<ServerConfig.Film> films, String arg) {
        String token = arg == null ? "" : arg.trim();
        try {
            int index = Integer.parseInt(token);
            if (index >= 1 && index <= films.size()) {
                return films.get(index - 1).id();
            }
            return null;
        } catch (NumberFormatException ignored) {
        }
        for (ServerConfig.Film film : films) {
            if (film.id().equalsIgnoreCase(token)) {
                return film.id();
            }
        }
        return null;
    }

    private static void finishVote(MinecraftServer server) {
        List<ServerConfig.Film> films = ServerConfig.films();
        if (films.isEmpty()) {
            state = State.IDLE;
            return;
        }
        Map<String, Integer> tally = new LinkedHashMap<>();
        for (String id : VOTES.values()) {
            tally.merge(id, 1, Integer::sum);
        }
        String winner = null;
        int best = -1;
        for (ServerConfig.Film film : films) {
            int count = tally.getOrDefault(film.id(), 0);
            // 平票时按片单顺序取靠前的，保证结果稳定、不需要二次投票。
            if (count > best) {
                best = count;
                winner = film.id();
            }
        }
        if (winner == null) {
            winner = films.get(0).id();
        }
        ServerConfig.Film film = null;
        for (ServerConfig.Film candidate : films) {
            if (candidate.id().equals(winner)) {
                film = candidate;
                break;
            }
        }
        if (film == null) {
            film = new ServerConfig.Film(winner, 60);
        }
        startShow(server, film, tally.getOrDefault(winner, 0));
    }

    private static void startShow(MinecraftServer server, ServerConfig.Film film, int votes) {
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(ServerConfig.CINEMA_DIMENSION.get()));
        ServerLevel level = server.getLevel(dimension);
        if (level == null) {
            broadcast(server, Component.literal("§c[露天影院] 维度不存在：" + ServerConfig.CINEMA_DIMENSION.get()));
            state = State.IDLE;
            return;
        }
        Vec3 center = new Vec3(ServerConfig.CINEMA_X.get(), ServerConfig.CINEMA_Y.get(), ServerConfig.CINEMA_Z.get());
        double yaw = Math.toRadians(ServerConfig.CINEMA_YAW.get());
        // 观众朝向 yaw：幕面法线朝观众，右轴 = 上 × 法线，保证幕布不会镜像。
        Vec3 look = new Vec3(-Math.sin(yaw), 0.0D, Math.cos(yaw));
        Vec3 normal = look.scale(-1.0D);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = up.cross(normal).normalize();
        float cell = (float) (SkyScreenSpec.BASE_WIDTH * ServerConfig.CINEMA_SCALE.get() / SkyScreenSpec.GRID_W);
        int duration = film.durationTicks();

        int sent = SkyScreenTrigger.broadcast(level, center, right, up, cell, duration, film.id());
        state = State.PLAYING;
        currentFilm = film;
        screenCenter = center;
        screenDimension = dimension;
        playEnd = now(server) + duration + 40L;
        VOTES.clear();

        broadcast(server, Component.literal("§6[露天影院] 开演：§f" + film.id()
                + (votes > 0 ? "§6（" + votes + " 票）" : "") + "§6，时长 " + film.seconds() + " 秒。"));
        if (sent == 0) {
            broadcast(server, Component.literal("§7[露天影院] 幕布附近暂时没有玩家，等有人靠近再看。"));
        }
    }

    private static void endShow(MinecraftServer server) {
        ServerConfig.Film film = currentFilm;
        state = State.IDLE;
        currentFilm = null;
        ServerLevel level = screenDimension == null ? null : server.getLevel(screenDimension);
        int handed = 0;
        if (film != null && level != null) {
            broadcast(server, Component.literal("§6[露天影院] 散场：《" + film.id() + "》放映结束。"));
            if (ServerConfig.CINEMA_SOUVENIR.get()) {
                double radius = ServerConfig.CINEMA_AUDIENCE_RADIUS.get();
                for (ServerPlayer player : level.players()) {
                    if (player.distanceToSqr(screenCenter) > radius * radius) {
                        continue;
                    }
                    ItemStack ticket = new ItemStack(UniversalScroll.CINEMA_TICKET.get());
                    if (!player.getInventory().add(ticket)) {
                        player.drop(ticket, false);
                    }
                    player.displayClientMessage(
                            Component.literal("§e[露天影院] 你收到了一张观影纪念票。"), true);
                    handed++;
                }
            }
        }
        if (handed > 0) {
            broadcast(server, Component.literal("§7[露天影院] " + handed + " 位观众拿到了纪念票。"));
        }
    }

    /** 手动中止活动（管理员）。 */
    public static void stop(MinecraftServer server) {
        boolean wasRunning = state != State.IDLE;
        state = State.IDLE;
        currentFilm = null;
        screenDimension = null;
        VOTES.clear();
        if (wasRunning) {
            broadcast(server, Component.literal("§7[露天影院] 活动已中止。"));
        }
    }

    public static Component status(MinecraftServer server) {
        List<ServerConfig.Film> films = ServerConfig.films();
        String filmsText = films.isEmpty()
                ? "（空，检查服务端配置 cinema.films）"
                : films.stream().map(f -> f.id() + "/" + f.seconds() + "s")
                        .collect(java.util.stream.Collectors.joining("，"));
        long now = now(server);
        String phase = switch (state) {
            case IDLE -> "空闲";
            case VOTING -> "投票中，还剩 " + Math.max(0, (voteDeadline - now) / 20) + " 秒";
            case PLAYING -> "放映中，还剩 " + Math.max(0, (playEnd - now) / 20) + " 秒";
        };
        String votes = VOTES.isEmpty() ? "0 票" : VOTES.size() + " 人已投票";
        return Component.literal(String.format(Locale.ROOT,
                "§6[露天影院] 状态：%s；%s；片单：%s；幕布：%s (%d, %d, %d)",
                phase, votes, filmsText, ServerConfig.CINEMA_DIMENSION.get(),
                (int) (double) ServerConfig.CINEMA_X.get(), (int) (double) ServerConfig.CINEMA_Y.get(),
                (int) (double) ServerConfig.CINEMA_Z.get()));
    }

    /** 当前正在放的片子；空闲时为 null。 */
    public static ServerConfig.Film currentFilm() {
        return currentFilm;
    }

    /** 投票中的候选列表，供 Tab 补全。 */
    public static List<String> candidateNames() {
        List<String> out = new ArrayList<>();
        List<ServerConfig.Film> films = ServerConfig.films();
        for (int i = 0; i < films.size(); i++) {
            out.add(String.valueOf(i + 1));
            out.add(films.get(i).id());
        }
        return out;
    }

    private static void broadcast(MinecraftServer server, Component message) {
        server.getPlayerList().broadcastSystemMessage(message, false);
    }
}
