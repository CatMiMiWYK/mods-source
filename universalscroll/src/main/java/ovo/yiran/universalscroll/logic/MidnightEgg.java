package ovo.yiran.universalscroll.logic;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import ovo.yiran.universalscroll.UniversalScroll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 午夜彩蛋：世界时间跨进午夜、且玩家身边没有别人时，只对这名玩家放一次环境音。
 * <p>
 * 弹窗（标题/副标题）与镜头旋转已改为可配置且默认关闭：
 * {@code midnight.title} / {@code midnight.shake}，两者默认 false；打开即恢复原行为。
 * 环境音、独处判定、冷却等其余逻辑不变。
 * <p>
 * 「不打扰别人」是硬要求：效果全部走单人包（{@code player.connection.send}），
 * 不调用任何会广播的 API，所以旁边的玩家看不到、听不到任何东西。
 * <p>
 * 每个世界每天只用一次（跨过 18000 那一刻判定一次），并且每名玩家还有独立的现实时间冷却，
 * 兜住「玩家在不同世界/反复进出」造成的重复触发。
 */
public final class MidnightEgg {
    private MidnightEgg() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");
    /** 服务端每秒检查一次。 */
    private static final int CHECK_INTERVAL = 20;
    /** 午夜时刻（世界时间 18000 = 第二天 00:00）。 */
    private static final long MIDNIGHT = 18000L;
    /** 判定窗口：跨进午夜后的这 20 tick 内算数。 */
    private static final long WINDOW = 20L;

    private static final Map<UUID, Long> LAST_TRIGGER = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Long> LAST_DAY = new ConcurrentHashMap<>();
    private static int counter;

    public static void tick(MinecraftServer server) {
        if (!ServerConfig.NIGHT_ENABLED.get()) {
            return;
        }
        if (++counter % CHECK_INTERVAL != 0) {
            return;
        }
        int aloneRadius = ServerConfig.NIGHT_ALONE_RADIUS.get();
        for (ServerLevel level : server.getAllLevels()) {
            long dayTime = level.getDayTime();
            long timeOfDay = dayTime % 24000L;
            if (timeOfDay < MIDNIGHT || timeOfDay >= MIDNIGHT + WINDOW) {
                continue;
            }
            long day = dayTime / 24000L;
            Long previous = LAST_DAY.get(level.dimension());
            if (previous != null && previous == day) {
                continue;
            }
            LAST_DAY.put(level.dimension(), day);
            for (ServerPlayer player : level.players()) {
                if (!isAlone(player, aloneRadius)) {
                    continue;
                }
                if (isCoolingDown(player)) {
                    continue;
                }
                fire(player);
            }
        }
    }

    /** 独处判定：同一世界内 `radius` 格范围内没有第二名玩家。 */
    private static boolean isAlone(ServerPlayer player, int radius) {
        double limit = radius * radius;
        List<ServerPlayer> players = player.serverLevel().players();
        for (ServerPlayer other : players) {
            if (other != player && other.distanceToSqr(player) <= limit) {
                return false;
            }
        }
        return true;
    }

    private static boolean isCoolingDown(ServerPlayer player) {
        Long last = LAST_TRIGGER.get(player.getUUID());
        if (last == null) {
            return false;
        }
        long cooldownMs = ServerConfig.NIGHT_COOLDOWN_MINUTES.get() * 60_000L;
        return System.currentTimeMillis() - last < cooldownMs;
    }

    private static void fire(ServerPlayer player) {
        LAST_TRIGGER.put(player.getUUID(), System.currentTimeMillis());
        int duration = ServerConfig.NIGHT_DURATION_TICKS.get();

        // 镜头旋转：默认关闭（midnight.shake=false）。
        // 如需恢复，把配置打开即可；效果本身仍复用 vertigo，客户端 VertigoCamera 未改动。
        if (ServerConfig.NIGHT_SHAKE.get()) {
            player.addEffect(new MobEffectInstance(
                    UniversalScroll.VERTIGO, duration, 0, false, false, false));
        }

        // 弹窗：标题 + 副标题 + 时间轴，默认关闭（midnight.title=false），只发给本人。
        if (ServerConfig.NIGHT_TITLE.get()) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(12, duration, 26));
            player.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("§8午夜")));
            player.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("§7「你还记得她的名字吗？」")));
        }

        // 环境音：风从很远的山谷里吹过来。这一部分保持原样。
        sendSound(player, SoundEvents.AMBIENT_CAVE, 0.55F, 0.82F);

        LOGGER.info("[universalscroll] 午夜彩蛋触发 {}", player.getGameProfile().getName());
    }

    /** 单人音效包：只让这名玩家听见，避免整片区域一起响。 */
    private static void sendSound(ServerPlayer player, Holder<net.minecraft.sounds.SoundEvent> sound,
                                  float volume, float pitch) {
        player.connection.send(new ClientboundSoundPacket(sound, SoundSource.AMBIENT,
                player.getX(), player.getY(), player.getZ(), volume, pitch,
                player.getRandom().nextLong()));
    }
}
