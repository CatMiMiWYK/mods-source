/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.world.entity.player.Player
 *  se.mickelus.mutil.network.AbstractPacket
 */
package se.mickelus.tetrawear.systems.energy.effects;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.effects.EnergyAttackEffect;

public class MissedSwingDrainEnergyPacket
extends AbstractPacket {
    public static final CustomPacketPayload.Type<MissedSwingDrainEnergyPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("tetrawear", "missed_swing_drain_energy"));

    @Override
    public CustomPacketPayload.Type<MissedSwingDrainEnergyPacket> type() {
        return TYPE;
    }

    boolean onlyCooldown;

    public MissedSwingDrainEnergyPacket() {
    }

    public MissedSwingDrainEnergyPacket(boolean onlyCooldown) {
        this.onlyCooldown = onlyCooldown;
    }

    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.onlyCooldown);
    }

    public void fromBytes(FriendlyByteBuf buffer) {
        this.onlyCooldown = buffer.readBoolean();
    }

    public void handle(Player player) {
        if (player.level().isClientSide() || !EnergySystem.isEffectivelyEnabled(player) || !EnergySystem.canUseEnergy(player)) {
            return;
        }
        if (EnergyAttackEffect.shouldMissCostEnergy(player)) {
            EnergyAttackEffect.drainEnergy(player);
        } else if (EnergyAttackEffect.shouldDisableEnergyRegeneration(player)) {
            EnergySystem.getOrCreate(player).triggerCooldown();
        }
    }
}

