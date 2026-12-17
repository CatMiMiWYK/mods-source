/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.food.FoodData
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraftforge.common.capabilities.Capability
 *  net.minecraftforge.common.capabilities.CapabilityManager
 *  net.minecraftforge.common.capabilities.CapabilityToken
 */
package se.mickelus.tetrawear.systems.temperature;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.level.biome.Biome;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import se.mickelus.tetrawear.systems.temperature.IPlayerTemperature;
import se.mickelus.tetrawear.systems.temperature.TemperaturePenalty;
import se.mickelus.tetrawear.systems.temperature.TemperatureSystem;

public class PlayerTemperature
implements IPlayerTemperature {
    public static Capability<IPlayerTemperature> capability = CapabilityManager.get((CapabilityToken)new CapabilityToken<IPlayerTemperature>(){});
    private float current;
    private float target = Float.MIN_VALUE;

    @Override
    public void tick(Player player) {
        if (!TemperatureSystem.isActive(player)) {
            return;
        }
        if (this.target == Float.MIN_VALUE) {
            this.current = this.target = this.calculateTargetTemperature(player);
        }
        if (player.m_9236_().m_46467_() % 100L == 0L) {
            this.target = this.calculateTargetTemperature(player);
        }
        if (this.current != this.target) {
            if ((double)Math.abs(this.current - this.target) < 0.5) {
                this.current = this.target;
            }
            this.current += this.getTemperatureChange();
        }
        this.generateHealth(player);
    }

    @Override
    public float getTemperatureChange() {
        if (this.current == this.target) {
            return 0.0f;
        }
        if (this.current > this.target) {
            if (this.current - this.target > -10.0f) {
                return -0.5f;
            }
            return -0.25f;
        }
        if (this.current - this.target > 10.0f) {
            return 0.5f;
        }
        return 0.25f;
    }

    @Override
    public float getCurrentTemperature() {
        return this.current;
    }

    @Override
    public float getTargetTemperature() {
        return this.target;
    }

    protected float calculateTargetTemperature(Player player) {
        float temp = ((Biome)player.m_9236_().m_204166_(player.m_20183_()).get()).m_47505_(player.m_20183_()) * 100.0f;
        long time = player.m_9236_().m_46468_() % 24000L;
        float multiplier = 1.0f;
        if (time < 6000L) {
            multiplier = 0.6f + (float)time / 6000.0f * 0.4f;
        } else if (time > 22000L) {
            multiplier = 0.4f + (float)(time - 22000L) / 2000.0f * 0.2f;
        } else if (time > 14000L) {
            multiplier = 1.0f - (float)(time - 14000L) / 8000.0f * 0.6f;
        }
        temp = temp > 0.0f ? (temp *= 0.2f * multiplier) : (temp *= 1.2f * (2.0f - multiplier));
        return temp;
    }

    private void generateHealth(Player player) {
        FoodData foodStats;
        TemperaturePenalty penalty;
        if (!player.m_9236_().f_46443_ && (penalty = TemperatureSystem.getTemperaturePenalty(this, player)) == null && (foodStats = player.m_36324_()).m_38702_() > 18 && player.m_21223_() < player.m_21233_()) {
            player.m_5634_(1.0f);
            foodStats.m_38703_(6.0f);
        }
    }
}

