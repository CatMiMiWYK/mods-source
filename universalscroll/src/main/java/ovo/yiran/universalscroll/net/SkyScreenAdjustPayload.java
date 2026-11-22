package ovo.yiran.universalscroll.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.logic.SkyScreenTrigger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 客户端 → 服务端：预览里调好的幕面摆放（片源 + 中心 + 两根轴 + 尺寸 + 时长）。
 * <p>
 * 直接传最终几何，而不是传角度让两端各算一遍——这样客户端看到的蓝图和别端看到的正式演出
 * 一定是同一个位置、同一个朝向。时长由选片方提供（它知道片源里有多少帧），服务端再兜底夹紧。
 */
public record SkyScreenAdjustPayload(float centerX, float centerY, float centerZ,
                                     float rightX, float rightY, float rightZ,
                                     float upX, float upY, float upZ,
                                     float scale, String videoId,
                                     int durationTicks) implements CustomPacketPayload {
    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");

    public static final Type<SkyScreenAdjustPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "sky_adjust"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkyScreenAdjustPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeFloat(payload.centerX());
                buf.writeFloat(payload.centerY());
                buf.writeFloat(payload.centerZ());
                buf.writeFloat(payload.rightX());
                buf.writeFloat(payload.rightY());
                buf.writeFloat(payload.rightZ());
                buf.writeFloat(payload.upX());
                buf.writeFloat(payload.upY());
                buf.writeFloat(payload.upZ());
                buf.writeFloat(payload.scale());
                buf.writeUtf(payload.videoId(), SkyScreenPayload.MAX_VIDEO_ID);
                buf.writeVarInt(payload.durationTicks());
            },
            buf -> new SkyScreenAdjustPayload(
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(),
                    buf.readUtf(SkyScreenPayload.MAX_VIDEO_ID),
                    buf.readVarInt()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SkyScreenAdjustPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                LOGGER.info("[universalscroll] 天幕确认 片源={} 中心=({}, {}, {}) 尺寸={} 时长={}",
                        payload.videoId(),
                        (int) payload.centerX(), (int) payload.centerY(), (int) payload.centerZ(),
                        payload.scale(), payload.durationTicks());
                SkyScreenTrigger.startPreview(player, payload);
            }
        });
    }
}
