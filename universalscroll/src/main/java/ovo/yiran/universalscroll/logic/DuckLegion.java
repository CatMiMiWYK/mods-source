package ovo.yiran.universalscroll.logic;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import ovo.yiran.universalscroll.UniversalScroll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 鸭鸭军团：同服同时戴小黄鸭头饰的人达到阈值，就来一段「合唱版」Sakura。
 * <p>
 * 「合唱」不是另一段录音，而是把同一句 Sakura 语音按三个声部（低八度、原调、高五度）
 * 错开 4 tick 叠在每个戴鸭子的玩家身上——听起来是几个声部在轮唱，且音源分散在各人位置，
 * 比在一个人身上叠三层更像一群人一起唱。
 * <p>
 * 扫描只看玩家头盔槽，跨维度统计，每 4 tick 一次；冷却用现实时间，重启服务器不会立刻重播。
 */
public final class DuckLegion {
    private DuckLegion() {
    }

    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");
    /** 每 4 tick 检查一次：全服玩家数很小，这个频率足够且几乎无开销。 */
    private static final int CHECK_INTERVAL = 4;
    /** 三个声部：音高与延迟（tick）。 */
    private static final float[] PITCHES = {0.86F, 1.0F, 1.26F};
    private static final int[] DELAYS = {0, 4, 8};

    private record Pending(long at, ServerPlayer player, float pitch) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();
    private static long lastChorusMs;
    private static int counter;

    public static void tick(MinecraftServer server) {
        if (!ServerConfig.DUCKS_ENABLED.get()) {
            PENDING.clear();
            return;
        }
        long gameTime = server.overworld().getGameTime();
        playPending(gameTime);
        if (++counter % CHECK_INTERVAL != 0) {
            return;
        }
        List<ServerPlayer> ducks = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
                if (!helmet.isEmpty() && helmet.is(UniversalScroll.DUCK_HEADWEAR.get())) {
                    ducks.add(player);
                }
            }
        }
        int threshold = ServerConfig.DUCKS_THRESHOLD.get();
        if (ducks.size() < threshold) {
            return;
        }
        long cooldownMs = ServerConfig.DUCKS_COOLDOWN_SECONDS.get() * 1000L;
        if (System.currentTimeMillis() - lastChorusMs < cooldownMs) {
            return;
        }
        lastChorusMs = System.currentTimeMillis();
        chorus(server, ducks, gameTime);
    }

    private static void chorus(MinecraftServer server, List<ServerPlayer> ducks, long gameTime) {
        for (ServerPlayer duck : ducks) {
            for (int voice = 0; voice < PITCHES.length; voice++) {
                PENDING.add(new Pending(gameTime + DELAYS[voice], duck, PITCHES[voice]));
            }
            ServerLevel level = duck.serverLevel();
            // 音符粒子在每个人头顶绽开，给“一起唱”一个可见的视觉锚点。
            level.sendParticles(ParticleTypes.NOTE,
                    duck.getX(), duck.getY() + 1.9D, duck.getZ(),
                    14, 0.5D, 0.35D, 0.5D, 0.0D);
        }
        String names = ducks.stream().map(p -> p.getGameProfile().getName())
                .collect(java.util.stream.Collectors.joining("、"));
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§e🦆 鸭鸭军团集结完毕（" + ducks.size() + " 只）：§f" + names),
                false);
        server.getPlayerList().broadcastSystemMessage(
                Component.literal("§7“Sakura，最好啦！”"), false);
        LOGGER.info("[universalscroll] 鸭鸭军团合唱触发，人数={} 名单={}", ducks.size(), names);
    }

    private static void playPending(long gameTime) {
        if (PENDING.isEmpty()) {
            return;
        }
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending pending = it.next();
            if (pending.at() > gameTime) {
                continue;
            }
            it.remove();
            ServerPlayer player = pending.player();
            if (player.isRemoved() || player.hasDisconnected()) {
                continue;
            }
            // 声源放在本人身上：合唱时每个人都是从自己头顶听到那一声。
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    UniversalScroll.SAKURA_VOICE.get(), SoundSource.PLAYERS,
                    1.7F, pending.pitch());
        }
    }
}
