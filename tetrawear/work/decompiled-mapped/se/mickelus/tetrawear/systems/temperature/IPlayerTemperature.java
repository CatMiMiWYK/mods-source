/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.player.Player
 */
package se.mickelus.tetrawear.systems.temperature;

import net.minecraft.world.entity.player.Player;

public interface IPlayerTemperature {
    public void tick(Player var1);

    public float getTemperatureChange();

    public float getCurrentTemperature();

    public float getTargetTemperature();
}

