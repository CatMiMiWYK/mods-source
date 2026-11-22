package com.gametechbc.traveloptics.network.compat;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 客户端 -> 服务端统一信封：消息 id + 旧式编码后的负载。 */
public record ServerboundPayload(int id, byte[] data) implements CustomPacketPayload {
    public static final Type<ServerboundPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("traveloptics", "sb"));

    public static final StreamCodec<FriendlyByteBuf, ServerboundPayload> CODEC =
            StreamCodec.of(
                    (FriendlyByteBuf buf, ServerboundPayload payload) -> {
                        buf.writeVarInt(payload.id);
                        buf.writeByteArray(payload.data);
                    },
                    (FriendlyByteBuf buf) -> new ServerboundPayload(buf.readVarInt(), buf.readByteArray())
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
