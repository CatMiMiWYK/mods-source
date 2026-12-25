package net.acetheeldritchking.art_of_forging.networking.packet;

import net.acetheeldritchking.art_of_forging.ArtOfForging;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class SoulChargedParticlesS2CPacket
        implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SoulChargedParticlesS2CPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ArtOfForging.MOD_ID, "soul_charged_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulChargedParticlesS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, SoulChargedParticlesS2CPacket::xPos,
            ByteBufCodecs.DOUBLE, SoulChargedParticlesS2CPacket::yPos,
            ByteBufCodecs.DOUBLE, SoulChargedParticlesS2CPacket::zPos,
            SoulChargedParticlesS2CPacket::new
    );
    private final double xPos;
    private final double yPos;
    private final double zPos;

    public SoulChargedParticlesS2CPacket(double xPos, double yPos, double zPos) {
        this.xPos = xPos;
        this.yPos = yPos;
        this.zPos = zPos;
    }

    private double xPos() {
        return this.xPos;
    }

    private double yPos() {
        return this.yPos;
    }

    private double zPos() {
        return this.zPos;
    }

    public void handle(IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            context.enqueueWork(() -> AoFClientPacketHandler.doSoulParticles(this.xPos, this.yPos, this.zPos));
        }
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
