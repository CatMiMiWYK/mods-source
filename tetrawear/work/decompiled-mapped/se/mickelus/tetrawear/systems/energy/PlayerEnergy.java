/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  se.mickelus.mutil.network.AbstractPacket
 */
package se.mickelus.tetrawear.systems.energy;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.attributes.AgilityAttribute;
import se.mickelus.tetrawear.systems.energy.EnergySystem;
import se.mickelus.tetrawear.systems.energy.SyncEnergyPacket;
import se.mickelus.tetrawear.systems.energy.effects.EnergyMiningEffect;
import se.mickelus.tetrawear.systems.stealth.StealthSystem;
import se.mickelus.tetrawear.systems.temperature.TemperatureSystem;

public class PlayerEnergy {
    private static final Logger logger = LogManager.getLogger();
    public double max;
    public double current;
    public double regen;
    public int cooldown;
    public boolean exhausted;
    Player player;

    public PlayerEnergy(Player player) {
        this.updateStats(player);
        this.current = this.max;
        this.cooldown = 0;
        this.exhausted = false;
        this.player = player;
    }

    public void serverTick() {
        this.tick();
        if (this.player.level().getGameTime() % (long)((Integer)ConfigHandler.server.energySyncRate.get()).intValue() == 0L) {
            this.syncToClient();
        }
    }

    public void syncToClient() {
        TetraWearMod.packetHandler.sendTo((AbstractPacket)new SyncEnergyPacket(this.current, this.cooldown, this.exhausted), (ServerPlayer)this.player);
    }

    public void tick() {
        if (this.shouldPreventRegenFromMovement()) {
            this.triggerCooldown();
        }
        EnergyMiningEffect.onEnergyTick(this.player, this);
        StealthSystem.onEnergyTick(this.player, this);
        if (this.cooldown <= 0) {
            if (this.current < this.max) {
                this.current = Math.min(this.max, this.current + this.getModifiedRegen());
            }
        } else {
            --this.cooldown;
        }
        if (this.exhausted && this.canClearExhaustion()) {
            this.exhausted = false;
        }
        if (this.player.level().getGameTime() % 20L == 0L) {
            this.updateStats(this.player);
        }
    }

    private boolean shouldPreventRegenFromMovement() {
        return this.player.isSprinting() && (Boolean)ConfigHandler.server.energyRegenSprintCooldown.get() != false;
    }

    private double getModifiedRegen() {
        if (this.exhausted) {
            return this.regen * EnergySystem.exhaustRegenFactor;
        }
        return this.regen;
    }

    private boolean canClearExhaustion() {
        double threshold = Mth.clamp((double)(EnergySystem.clearExhaustFactor * this.max), (double)EnergySystem.clearExhaustMin, (double)EnergySystem.clearExhaustMax);
        return this.current >= threshold;
    }

    private void updateStats(Player player) {
        double agility = player.getAttributeValue((Attribute)AgilityAttribute.attribute.get());
        this.max = agility * EnergySystem.maxAgilityBonus;
        this.regen = EnergySystem.regenBase + agility * EnergySystem.regenAgilityBonus;
        this.applyTemperaturePenalties(player);
        this.current = Math.min(this.current, this.max);
    }

    private void applyTemperaturePenalties(Player player) {
        TemperatureSystem.getTemperaturePenalty(player).ifPresent(penalty -> {
            if (penalty.isCold()) {
                this.regen *= penalty.isSevere() ? EnergySystem.regenFreezingMultiplier : EnergySystem.regenColdMultiplier;
            } else {
                this.max *= penalty.isSevere() ? EnergySystem.maxSearingMultiplier : EnergySystem.maxHotMultiplier;
            }
        });
    }

    public void onSyncPacket(double current, int cooldown, boolean exhausted) {
        if (current != this.current) {
            logger.debug("Syncing energy, was: {}, got: {}", (Object)this.current, (Object)current);
        }
        if (Mth.abs((int)(this.cooldown - cooldown)) > 1) {
            logger.debug("Syncing energy cooldown, was: {}, got: {}", (Object)this.cooldown, (Object)cooldown);
        }
        if (exhausted != this.exhausted) {
            logger.debug("Syncing energy exhaustion, was: {}, got: {}", (Object)this.exhausted, (Object)exhausted);
        }
        this.current = current;
        if (Mth.abs((int)(this.cooldown - cooldown)) > 1) {
            this.cooldown = cooldown;
        }
        this.exhausted = exhausted;
    }

    public void drain(double amount) {
        this.current = Math.max(0.0, this.current - amount);
        this.cooldown = EnergySystem.regenDelay;
        if (this.current <= 0.0) {
            this.exhausted = true;
        }
    }

    public void triggerCooldown() {
        this.cooldown = EnergySystem.regenDelay;
    }

    public boolean isFull() {
        return this.current >= this.max;
    }

    public double getCurrent() {
        return this.current;
    }
}

