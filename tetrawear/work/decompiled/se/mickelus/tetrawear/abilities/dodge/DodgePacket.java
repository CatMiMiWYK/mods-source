/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.world.entity.player.Player
 *  se.mickelus.mutil.network.AbstractPacket
 */
package se.mickelus.tetrawear.abilities.dodge;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetrawear.abilities.dodge.Dodge;
import se.mickelus.tetrawear.abilities.dodge.DodgeDirection;

public class DodgePacket
extends AbstractPacket {
    DodgeDirection direction;

    public DodgePacket(DodgeDirection direction) {
        this.direction = direction;
    }

    public DodgePacket() {
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeByte(this.direction.ordinal());
    }

    public void fromBytes(FriendlyByteBuf buffer) {
        byte ordinal = buffer.readByte();
        this.direction = ordinal >= 0 && ordinal < DodgeDirection.values().length ? DodgeDirection.values()[ordinal] : DodgeDirection.front;
    }

    public void handle(Player player) {
        Dodge.dodgePlayer(player, this.direction);
    }
}

