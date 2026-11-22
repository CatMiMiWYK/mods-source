package com.gametechbc.traveloptics.network.compat;

import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** 旧版 PacketDistributor 目标参数的最小兼容实现。 */
public final class PacketDistributor {
    public enum Kind {
        PLAYER,
        ALL,
        TRACKING_ENTITY
    }

    public static final class PacketTarget {
        private final Kind kind;
        private final ServerPlayer player;
        private final Entity entity;

        private PacketTarget(Kind kind, ServerPlayer player, Entity entity) {
            this.kind = kind;
            this.player = player;
            this.entity = entity;
        }

        public Kind kind() {
            return this.kind;
        }

        public ServerPlayer player() {
            return this.player;
        }

        public Entity entity() {
            return this.entity;
        }
    }

    public static final class PlayerTarget {
        public PacketTarget with(Supplier<? extends ServerPlayer> supplier) {
            return new PacketTarget(Kind.PLAYER, supplier.get(), null);
        }
    }

    public static final class AllTarget {
        public PacketTarget noArg() {
            return new PacketTarget(Kind.ALL, null, null);
        }
    }

    public static final class TrackingEntityTarget {
        public PacketTarget with(Supplier<? extends Entity> supplier) {
            return new PacketTarget(Kind.TRACKING_ENTITY, null, supplier.get());
        }
    }

    public static final PlayerTarget PLAYER = new PlayerTarget();
    public static final AllTarget ALL = new AllTarget();
    public static final TrackingEntityTarget TRACKING_ENTITY = new TrackingEntityTarget();

    private PacketDistributor() {
    }

    public static <MSG> void sendToServer(MSG message) {
        com.gametechbc.traveloptics.init.TravelopticsMessages.INSTANCE.sendToServer(message);
    }

    public static <MSG> void sendToPlayer(ServerPlayer player, MSG message) {
        com.gametechbc.traveloptics.init.TravelopticsMessages.INSTANCE.send(PLAYER.with(() -> player), message);
    }

    public static <MSG> void sendToAllPlayers(MSG message) {
        com.gametechbc.traveloptics.init.TravelopticsMessages.INSTANCE.send(ALL.noArg(), message);
    }

    public static <MSG> void sendToPlayersTrackingEntity(Entity entity, MSG message) {
        com.gametechbc.traveloptics.init.TravelopticsMessages.INSTANCE.send(TRACKING_ENTITY.with(() -> entity), message);
    }

    public static <MSG> void sendToPlayersTrackingEntityAndSelf(Entity entity, MSG message) {
        sendToPlayersTrackingEntity(entity, message);
        if (entity instanceof ServerPlayer serverPlayer) {
            sendToPlayer(serverPlayer, message);
        }
    }
}
