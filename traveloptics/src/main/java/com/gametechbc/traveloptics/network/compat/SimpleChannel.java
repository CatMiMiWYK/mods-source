package com.gametechbc.traveloptics.network.compat;

import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * 以 1.21.1 的 CustomPacketPayload 机制承载 1.20.1 SimpleChannel 的注册方式。
 * 每个方向只注册一个负载类型，内部按 id 分派到原有消息类，避免逐个重写 40 多个消息类。
 */
public final class SimpleChannel {
    @FunctionalInterface
    public interface PacketConsumer<MSG> {
        void accept(MSG message, Supplier<Context> context);
    }

    private static final class Entry {
        final int id;
        final NetworkDirection direction;
        final Function<FriendlyByteBuf, Object> decoder;
        final BiConsumer<Object, FriendlyByteBuf> encoder;
        final PacketConsumer<Object> consumer;

        Entry(int id, NetworkDirection direction,
              Function<FriendlyByteBuf, Object> decoder,
              BiConsumer<Object, FriendlyByteBuf> encoder,
              PacketConsumer<Object> consumer) {
            this.id = id;
            this.direction = direction;
            this.decoder = decoder;
            this.encoder = encoder;
            this.consumer = consumer;
        }
    }

    private final ResourceLocation name;
    private final Map<Integer, Entry> toServer = new HashMap<>();
    private final Map<Integer, Entry> toClient = new HashMap<>();
    private final Map<Class<?>, Entry> byClass = new HashMap<>();

    public SimpleChannel(ResourceLocation name) {
        this.name = name;
    }

    public <MSG> MessageBuilder<MSG> messageBuilder(Class<MSG> type, int id, NetworkDirection direction) {
        return new MessageBuilder<>(this, type, id, direction);
    }

    private void addEntry(Class<?> type, Entry entry) {
        if (entry.direction == NetworkDirection.PLAY_TO_SERVER) {
            this.toServer.put(entry.id, entry);
        } else {
            this.toClient.put(entry.id, entry);
        }
        this.byClass.put(type, entry);
    }

    public void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(ServerboundPayload.TYPE, ServerboundPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> dispatch(this.toServer, payload.id(), payload.data(), context)));
        registrar.playToClient(ClientboundPayload.TYPE, ClientboundPayload.CODEC,
                (payload, context) -> context.enqueueWork(() -> dispatch(this.toClient, payload.id(), payload.data(), context)));
    }

    private static void dispatch(Map<Integer, Entry> table, int id, byte[] data, IPayloadContext context) {
        Entry entry = table.get(id);
        if (entry == null) {
            return;
        }
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        Object message;
        try {
            message = entry.decoder.apply(buf);
        } finally {
            buf.release();
        }
        ServerPlayer sender = context.player() instanceof ServerPlayer player ? player : null;
        entry.consumer.accept(message, () -> new Context(sender));
    }

    private static byte[] encode(Entry entry, Object message) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            entry.encoder.accept(message, buf);
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return data;
        } finally {
            buf.release();
        }
    }

    public <MSG> void sendToServer(MSG message) {
        Entry entry = this.byClass.get(message.getClass());
        if (entry == null) {
            return;
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new ServerboundPayload(entry.id, encode(entry, message)));
    }

    public <MSG> void send(PacketDistributor.PacketTarget target, MSG message) {
        Entry entry = this.byClass.get(message.getClass());
        if (entry == null) {
            return;
        }
        byte[] data = encode(entry, message);
        switch (target.kind()) {
            case PLAYER -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(
                    target.player(), new ClientboundPayload(entry.id, data));
            case ALL -> net.neoforged.neoforge.network.PacketDistributor.sendToAllPlayers(
                    new ClientboundPayload(entry.id, data));
            case TRACKING_ENTITY -> net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(
                    target.entity(), new ClientboundPayload(entry.id, data));
            default -> {
            }
        }
    }

    public ResourceLocation name() {
        return this.name;
    }

    public static final class MessageBuilder<MSG> {
        private final SimpleChannel channel;
        private final Class<MSG> type;
        private final int id;
        private final NetworkDirection direction;
        private Function<FriendlyByteBuf, MSG> decoder;
        private BiConsumer<MSG, FriendlyByteBuf> encoder;
        private PacketConsumer<MSG> consumer;

        private MessageBuilder(SimpleChannel channel, Class<MSG> type, int id, NetworkDirection direction) {
            this.channel = channel;
            this.type = type;
            this.id = id;
            this.direction = direction;
        }

        public MessageBuilder<MSG> decoder(Function<FriendlyByteBuf, MSG> decoder) {
            this.decoder = decoder;
            return this;
        }

        public MessageBuilder<MSG> encoder(BiConsumer<MSG, FriendlyByteBuf> encoder) {
            this.encoder = encoder;
            return this;
        }

        public MessageBuilder<MSG> consumerMainThread(PacketConsumer<MSG> consumer) {
            this.consumer = consumer;
            return this;
        }

        public void add() {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Function<FriendlyByteBuf, Object> dec = (Function) this.decoder;
            @SuppressWarnings({"unchecked", "rawtypes"})
            BiConsumer<Object, FriendlyByteBuf> enc = (BiConsumer) this.encoder;
            @SuppressWarnings({"unchecked", "rawtypes"})
            PacketConsumer<Object> con = (PacketConsumer) this.consumer;
            this.channel.addEntry(this.type, new Entry(this.id, this.direction, dec, enc, con));
        }
    }
}
