package se.mickelus.tetrawear.abilities.dodge;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.network.AbstractPacket;

public class DodgePacket extends AbstractPacket {
    public static final CustomPacketPayload.Type<DodgePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("tetrawear", "dodge"));

    DodgeDirection direction;

    public DodgePacket(DodgeDirection direction) {
        this.direction = direction;
    }

    public DodgePacket() {
    }

    @Override
    public Type<DodgePacket> type() {
        return TYPE;
    }

    @Override
    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeByte(this.direction.ordinal());
    }

    @Override
    public void fromBytes(FriendlyByteBuf buffer) {
        byte ordinal = buffer.readByte();
        this.direction = ordinal >= 0 && ordinal < DodgeDirection.values().length ? DodgeDirection.values()[ordinal] : DodgeDirection.front;
    }

    @Override
    public void handle(Player player) {
        Dodge.dodgePlayer(player, this.direction);
    }
}
