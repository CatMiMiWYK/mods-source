/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.world.entity.player.Player
 *  se.mickelus.mutil.network.AbstractPacket
 */
package se.mickelus.tetrawear.systems.energy;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetrawear.systems.energy.EnergySystem;

public class SyncEnergyPacket
extends AbstractPacket {
    public static final CustomPacketPayload.Type<SyncEnergyPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("tetrawear", "sync_energy"));

    @Override
    public CustomPacketPayload.Type<SyncEnergyPacket> type() {
        return TYPE;
    }

    double current;
    int cooldown;
    boolean exhausted;

    public SyncEnergyPacket() {
    }

    public SyncEnergyPacket(double current, int cooldown, boolean exhausted) {
        this.current = current;
        this.cooldown = cooldown;
        this.exhausted = exhausted;
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeDouble(this.current);
        buffer.writeInt(this.cooldown);
        buffer.writeBoolean(this.exhausted);
    }

    public void fromBytes(FriendlyByteBuf buffer) {
        this.current = buffer.readDouble();
        this.cooldown = buffer.readInt();
        this.exhausted = buffer.readBoolean();
    }

    public void handle(Player player) {
        if (player.level().isClientSide()) {
            EnergySystem.getOrCreate(player).onSyncPacket(this.current, this.cooldown, this.exhausted);
        }
    }
}

