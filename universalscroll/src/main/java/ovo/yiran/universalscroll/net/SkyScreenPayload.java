package ovo.yiran.universalscroll.net;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.client.ClientHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 服务端 → 客户端：天幕开场。
 * <p>
 * 只携带片源 id、幕布中心、两根轴、格子大小与时长，逐帧画面由客户端本地的片源包解码，
 * 因此整场演出只有这一个包，演出期间没有任何流量。
 */
public record SkyScreenPayload(int showId, String videoId,
                               float centerX, float centerY, float centerZ,
                               float rightX, float rightY, float rightZ,
                               float upX, float upY, float upZ,
                               int durationTicks, float cell) implements CustomPacketPayload {
    private static final Logger LOGGER = LoggerFactory.getLogger("universalscroll");
    /** 片源 id 的最大长度，与配置目录里的文件名长度上限对齐。 */
    public static final int MAX_VIDEO_ID = 48;

    public static final Type<SkyScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "sky_screen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SkyScreenPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeVarInt(payload.showId());
                buf.writeUtf(payload.videoId(), MAX_VIDEO_ID);
                buf.writeFloat(payload.centerX());
                buf.writeFloat(payload.centerY());
                buf.writeFloat(payload.centerZ());
                buf.writeFloat(payload.rightX());
                buf.writeFloat(payload.rightY());
                buf.writeFloat(payload.rightZ());
                buf.writeFloat(payload.upX());
                buf.writeFloat(payload.upY());
                buf.writeFloat(payload.upZ());
                buf.writeVarInt(payload.durationTicks());
                buf.writeFloat(payload.cell());
            },
            buf -> new SkyScreenPayload(
                    buf.readVarInt(),
                    buf.readUtf(MAX_VIDEO_ID),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(),
                    buf.readVarInt(), buf.readFloat()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SkyScreenPayload payload, IPayloadContext context) {
        LOGGER.info("[universalscroll] 天幕包到达客户端 showId={} 片源={} duration={} cell={}",
                payload.showId(), payload.videoId(), payload.durationTicks(), payload.cell());
        context.enqueueWork(() -> ClientHooks.startSkyScreen(payload));
    }
}
