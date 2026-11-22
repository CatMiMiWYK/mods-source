package com.gametechbc.traveloptics.network.compat;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 服务端 -> 客户端统一信封：消息 id + 旧式编码后的负载。 */
public record ClientboundPayload(int id, byte[] data) implements CustomPacketPayload {
    public static final Type<ClientboundPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("traveloptics", "cb"));

    public static final StreamCodec<FriendlyByteBuf, ClientboundPayload> CODEC =
            StreamCodec.of(
                    (FriendlyByteBuf buf, ClientboundPayload payload) -> {
                        buf.writeVarInt(payload.id);
                        buf.writeByteArray(payload.data);
                    },
                    (FriendlyByteBuf buf) -> new ClientboundPayload(buf.readVarInt(), buf.readByteArray())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
